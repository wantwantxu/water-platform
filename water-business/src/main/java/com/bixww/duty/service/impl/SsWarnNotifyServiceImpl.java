package com.bixww.duty.service.impl;

import com.bixww.threshold.model.SsConfigWarn;
import com.bixww.threshold.service.SsConfigWarnService;
import com.bixww.threshold.service.SsRelConfigWarnNotifyRuleService;
import com.bixww.duty.config.ThresholdFields;
import com.bixww.duty.config.WarnType;
import com.bixww.duty.dto.NotifyParamsDTO;
import com.bixww.duty.dto.NotifyResponseDTO;
import com.bixww.duty.mapper.SsWarnLogMapper;
import com.bixww.duty.model.SsWarnLog;
import com.bixww.duty.service.SsWarnLogService;
import com.bixww.duty.service.SsWarnNotifyService;
import com.bixww.notify.api.v1.config.NotifyMethodEnum;
import com.bixww.notify.api.v1.dto.NotifyResult;
import com.bixww.notify.api.v1.dto.NotifyRuleRequest;
import com.bixww.notify.api.v1.service.NotifyMiddlewareService;
import com.bixww.xcommon.constants.HandleStatusEnum;
import com.bixww.xcommon.constants.WarnTypeEnum;
import com.bixww.xcommon.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 告警通知发送服务。
 * <p>
 * 职责：根据告警配置查找通知规则，组装请求后委托 notify-hub 发送首级通知；
 * 升级调度由 notify-hub 内部完成，本类不参与。
 * </p>
 */
@Service
public class SsWarnNotifyServiceImpl implements SsWarnNotifyService {
    private static final Logger log = LoggerFactory.getLogger(SsWarnNotifyServiceImpl.class);
    /**
     * 报警去重时间窗口（毫秒）。
     * <p>
     * 同一测站 + 同一报警类型 + 同一通知目标，在该窗口内只发送一次通知。
     * 窗口必须大于报警检测扫描间隔（{@code WarnJobScheduler} 为 5 分钟），
     * 否则水位持续超限期间，每轮扫描都会因窗口已过期而重复触发通知。
     * 默认 30 分钟，覆盖多轮 5 分钟扫描，确保"持续超限"不再反复打扰。
     * </p>
     */
    private static final long DEDUP_WINDOW_MS = 30 * 60 * 1000L;
    private static final ConcurrentHashMap<String, Long> RECENT_SEND_CACHE = new ConcurrentHashMap<>();

    @Autowired
    private SsConfigWarnService configWarnService;
    @Autowired
    private SsRelConfigWarnNotifyRuleService relConfigWarnNotifyRuleService;
    @Autowired
    private SsWarnLogService warnLogService;
    @Autowired
    private SsWarnLogMapper warnLogMapper;
    @Autowired
    private NotifyMiddlewareService notifyMiddlewareService;

    /**
     * 发送告警通知。
     *
     * @param notifyParamsDTO 告警及通知目标参数
     * @return 发送结果
     */
    @Override
    public NotifyResponseDTO send(NotifyParamsDTO notifyParamsDTO) {
        String stcd = notifyParamsDTO.getStcd();
        String warnType = notifyParamsDTO.getWarnType();
        String targetType = notifyParamsDTO.getTargetType();
        boolean manual = Boolean.TRUE.equals(notifyParamsDTO.getManual());
        log.info("[告警通知] 开始处理 warnLogId={}, stcd={}, warnType={}, targetType={}, manual={}",
                notifyParamsDTO.getWarnLogId(), stcd, warnType, targetType, manual);

        if (!manual && alreadySentByWarnLog(notifyParamsDTO)) {
            log.info("告警日志已发送，跳过重复通知。warnLogId={}, targetType={}", notifyParamsDTO.getWarnLogId(), targetType);
            return new NotifyResponseDTO(true, 200, "duplicate skipped");
        }

        String dedupKey = buildDedupKey(notifyParamsDTO);
        if (!manual && isDuplicateInWindow(dedupKey)) {
            log.info("命中短时去重窗口，跳过重复通知。dedupKey={}", dedupKey);
            // 窗口内已成功通知过同站同类型：本条告警记为已发送，避免一直 pending
            markNotifySuccess(notifyParamsDTO.getWarnLogId(), targetType);
            return new NotifyResponseDTO(true, 200, "duplicate skipped");
        }

        SsConfigWarn ssConfigWarn = configWarnService.getByStcdAndWarnType(stcd, warnType);
        if (ssConfigWarn == null) {
            RECENT_SEND_CACHE.remove(dedupKey);
            String msg = "未找到报警配置（站码=" + stcd + "，类型=" + warnType + "）";
            markNotifyFailed(notifyParamsDTO.getWarnLogId(), targetType, msg);
            return new NotifyResponseDTO(false, 500, msg);
        }

        List<Integer> ruleList = relConfigWarnNotifyRuleService.listRuleIdByConfigWarnId(ssConfigWarn.getId())
                .stream()
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (ruleList.isEmpty()) {
            RECENT_SEND_CACHE.remove(dedupKey);
            String msg = "未关联通知规则，请在报警配置中选择通知规则（站码=" + stcd + "，类型=" + warnType + "）";
            log.warn("[告警通知] 无关联通知规则 configWarnId={}, stcd={}, warnType={}",
                    ssConfigWarn.getId(), stcd, warnType);
            markNotifyFailed(notifyParamsDTO.getWarnLogId(), targetType, msg);
            return new NotifyResponseDTO(false, 500, msg);
        }
        log.info("[告警通知] 命中通知规则 warnLogId={}, ruleIds={}", notifyParamsDTO.getWarnLogId(), ruleList);

        if (!ensureThresholdFromConfig(notifyParamsDTO, ssConfigWarn)) {
            RECENT_SEND_CACHE.remove(dedupKey);
            String msg = "告警阈值缺失，无法发送通知（请检查配置 thresholdMin/thresholdMax）";
            markNotifyFailed(notifyParamsDTO.getWarnLogId(), targetType, msg);
            return new NotifyResponseDTO(false, 500, msg);
        }

        final NotifyRuleRequest request;
        try {
            request = toNotifyRuleRequest(notifyParamsDTO, ruleList);
        } catch (IllegalStateException ex) {
            RECENT_SEND_CACHE.remove(dedupKey);
            String msg = ex.getMessage() != null ? ex.getMessage() : "组装通知请求失败";
            log.error("[告警通知] 组装请求失败 warnLogId={}, msg={}", notifyParamsDTO.getWarnLogId(), msg);
            markNotifyFailed(notifyParamsDTO.getWarnLogId(), targetType, msg);
            return new NotifyResponseDTO(false, 500, msg);
        }
        request.setManual(manual);
        if (manual) {
            request.setForceMethod(NotifyMethodEnum.VOICE_CALL.getCode());
        }
        log.info("[告警通知] 调用中间件 warnLogId={}, forceMethod={}, manual={}, warnType={}",
                notifyParamsDTO.getWarnLogId(), request.getForceMethod(), manual, request.getWarnType());
        NotifyResult result;
        try {
            result = notifyMiddlewareService.sendNotifyByRule(request);
        } catch (Exception ex) {
            RECENT_SEND_CACHE.remove(dedupKey);
            String msg = "通知中间件异常：" + ex.getMessage();
            log.error("[告警通知] 中间件异常 warnLogId={}", notifyParamsDTO.getWarnLogId(), ex);
            markNotifyFailed(notifyParamsDTO.getWarnLogId(), targetType, msg);
            return new NotifyResponseDTO(false, 500, msg);
        }
        log.info("[告警通知] 中间件返回 warnLogId={}, success={}, message={}, channels={}, targets={}",
                notifyParamsDTO.getWarnLogId(),
                result.isSuccess(),
                result.getMessage(),
                result.getSuccessChannels(),
                result.getSuccessTargets());
        boolean success = result.isSuccess();
        String responseBody = result.getMessage();

        if (manual) {
            if (!isVoiceDispatchSuccess(result)) {
                RECENT_SEND_CACHE.remove(dedupKey);
                String detail = buildManualVoiceFailureMessage(result);
                log.warn("人工语音通知未实际拨出 warnLogId={}, detail={}", notifyParamsDTO.getWarnLogId(), detail);
                markNotifyFailed(notifyParamsDTO.getWarnLogId(), targetType, detail);
                return new NotifyResponseDTO(false, 500, detail);
            }
            responseBody = "语音电话已发起，共拨打 " + result.getSuccessTargets().size() + " 个号码";
            success = true;
        }

        if (success) {
            log.info("通知发送成功 warnLogId={}, manual={}", notifyParamsDTO.getWarnLogId(), manual);
            markNotifySuccess(notifyParamsDTO.getWarnLogId(), targetType);
            if (manual && notifyParamsDTO.getWarnLogId() != null) {
                warnLogService.updateHandleStatus(notifyParamsDTO.getWarnLogId(), HandleStatusEnum.NOTIFIED.getCode());
            }
            return new NotifyResponseDTO(true, 200, responseBody);
        }

        RECENT_SEND_CACHE.remove(dedupKey);
        String failMsg = StringUtils.isNotBlank(responseBody) ? responseBody : "通知发送失败";
        log.warn("通知发送失败 warnLogId={}, body={}", notifyParamsDTO.getWarnLogId(), failMsg);
        markNotifyFailed(notifyParamsDTO.getWarnLogId(), targetType, failMsg);
        return new NotifyResponseDTO(false, 500, failMsg);
    }

    /**
     * 人工语音通知：仅需 warnLogId，从告警日志补齐语音模板参数后强制拨打语音。
     * <p>与自动通知分离：不走 30 分钟去重/已发送拦截，也不受规则频率限制。</p>
     */
    @Override
    public NotifyResponseDTO sendManualVoice(Integer warnLogId) {
        if (warnLogId == null) {
            return new NotifyResponseDTO(false, 500, "缺少报警记录ID");
        }
        SsWarnLog warnLog = warnLogMapper.selectById(warnLogId);
        if (warnLog == null) {
            return new NotifyResponseDTO(false, 500, "报警记录不存在：" + warnLogId);
        }
        if (!StringUtils.isNotBlank(warnLog.getStcd()) || !StringUtils.isNotBlank(warnLog.getWarnType())) {
            return new NotifyResponseDTO(false, 500, "报警记录缺少测站或报警类型，无法发通知");
        }

        String stcd = warnLog.getStcd();
        String warnType = warnLog.getWarnType();
        String targetType = "internal";

        SsConfigWarn ssConfigWarn = configWarnService.getByStcdAndWarnType(stcd, warnType);
        if (ssConfigWarn == null) {
            String msg = "未找到报警配置（站码=" + stcd + "，类型=" + warnType + "）";
            markNotifyFailed(warnLogId, targetType, msg);
            return new NotifyResponseDTO(false, 500, msg);
        }

        List<Integer> ruleList = relConfigWarnNotifyRuleService.listRuleIdByConfigWarnId(ssConfigWarn.getId())
                .stream()
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (ruleList.isEmpty()) {
            log.warn("[人工语音] 无关联通知规则 configWarnId={}, stcd={}, warnType={}",
                    ssConfigWarn.getId(), stcd, warnType);
            String msg = "未关联通知规则，请在报警配置中选择通知规则";
            markNotifyFailed(warnLogId, targetType, msg);
            return new NotifyResponseDTO(false, 500, msg);
        }

        NotifyParamsDTO dto = new NotifyParamsDTO();
        dto.setWarnLogId(warnLogId);
        dto.setStcd(stcd);
        dto.setStnm(warnLog.getStnm());
        dto.setWarnType(warnType);
        dto.setTriggerValue(warnLog.getTriggerValue());
        dto.setRtValue(warnLog.getRtValue());
        dto.setThresholdValue(warnLog.getThresholdValue());
        dto.setDuration(warnLog.getDuration());
        if (warnLog.getTm() != null) {
            dto.setTm(warnLog.getTm().toString());
        }
        dto.setTargetType(targetType);
        dto.setManual(true);

        if (!ensureThresholdFromConfig(dto, ssConfigWarn)) {
            String msg = "告警阈值缺失，无法发送通知";
            markNotifyFailed(warnLogId, targetType, msg);
            return new NotifyResponseDTO(false, 500, msg);
        }

        NotifyRuleRequest request = toNotifyRuleRequest(dto, ruleList);
        // 人工拨打：强制语音 + 标记 manual，跳过中间件/语音侧全部频控
        request.setManual(true);
        request.setForceMethod(NotifyMethodEnum.VOICE_CALL.getCode());

        log.info("[人工语音] 发起拨打（不限频） warnLogId={}, stcd={}, warnType={}, triggerValue={}, ruleIds={}",
                warnLogId, stcd, warnType, dto.getTriggerValue(), ruleList);
        NotifyResult result = notifyMiddlewareService.sendNotifyByRule(request);
        log.info("[人工语音] 中间件返回 warnLogId={}, success={}, message={}, channels={}, targets={}",
                warnLogId, result.isSuccess(), result.getMessage(),
                result.getSuccessChannels(), result.getSuccessTargets());

        if (!isVoiceDispatchSuccess(result)) {
            String detail = buildManualVoiceFailureMessage(result);
            log.warn("[人工语音] 未实际拨出 warnLogId={}, detail={}", warnLogId, detail);
            markNotifyFailed(warnLogId, targetType, detail);
            return new NotifyResponseDTO(false, 500, detail);
        }

        String responseBody = "语音电话已发起，共拨打 " + result.getSuccessTargets().size() + " 个号码";
        markNotifySuccess(warnLogId, targetType);
        warnLogService.updateHandleStatus(warnLogId, HandleStatusEnum.NOTIFIED.getCode());
        log.info("[人工语音] 拨打成功 warnLogId={}, targets={}", warnLogId, result.getSuccessTargets());
        return new NotifyResponseDTO(true, 200, responseBody);
    }

    /**
     * 告警日志若未写入阈值，从配置补齐后再发通知。
     * <p>
     * 超限类读 thresholdMin；偏低/枯水类读 thresholdMax（见 {@link ThresholdFields}）。
     * 电站水位超限的 max 是正常蓄水位，禁止回落。
     * </p>
     *
     * @return false 表示无法补齐，调用方应拒绝发送
     */
    private boolean ensureThresholdFromConfig(NotifyParamsDTO dto, SsConfigWarn config) {
        if (dto.getThresholdValue() != null) {
            return true;
        }
        if (!WarnTypeEnum.requiresMeasuredAndThreshold(dto.getWarnType())) {
            return true;
        }
        if (config == null) {
            return false;
        }
        BigDecimal fromConfig = resolveThresholdForNotify(dto.getWarnType(), config);
        if (fromConfig == null) {
            log.error("[告警通知] 告警与配置均无可用阈值，拒绝发送。stcd={}, warnType={}, configId={}, min={}, max={}",
                    dto.getStcd(), dto.getWarnType(), config.getId(),
                    config.getThresholdMin(), config.getThresholdMax());
            return false;
        }
        log.warn("[告警通知] 告警日志阈值为空，已从配置补齐 threshold={}。stcd={}, warnType={}",
                fromConfig, dto.getStcd(), dto.getWarnType());
        dto.setThresholdValue(fromConfig);
        return true;
    }

    /**
     * 按报警类型语义从配置取通知用阈值。
     */
    private BigDecimal resolveThresholdForNotify(String warnType, SsConfigWarn config) {
        if (isUnderLimitWarnType(warnType)) {
            return ThresholdFields.resolveUnderLimit(config);
        }
        // 电站水位超限：max=正常蓄水位，绝不能当报警阈值
        if (WarnType.Type.POWERSTATION_WATER_OVER.getCode().equals(warnType)) {
            return config.getThresholdMin();
        }
        // 其它超限类：只用 min（脏数据也不要用 max 冒充，避免再踩蓄水位问题）
        return config.getThresholdMin();
    }

    private boolean isUnderLimitWarnType(String warnType) {
        if (!StringUtils.isNotBlank(warnType)) {
            return false;
        }
        return WarnType.Type.LOW_VOLTAGE.getCode().equals(warnType)
                || WarnType.Type.WATER_DRY.getCode().equals(warnType)
                || WarnType.Type.WATER_DRY_YELLOW.getCode().equals(warnType)
                || WarnType.Type.WATER_DRY_ORANGE.getCode().equals(warnType)
                || WarnType.Type.WATER_DRY_RED.getCode().equals(warnType)
                || WarnType.Type.FLOW_DRY.getCode().equals(warnType)
                || WarnType.Type.FLOW_DRY_YELLOW.getCode().equals(warnType)
                || WarnType.Type.FLOW_DRY_ORANGE.getCode().equals(warnType)
                || WarnType.Type.FLOW_DRY_RED.getCode().equals(warnType);
    }

    /**
     * 将 duty 侧通知参数转换为 notify-hub 请求体。
     *
     * @param dto     告警通知参数
     * @param ruleIds 关联的通知规则 ID 列表
     * @return notify-hub 请求对象
     */
    private NotifyRuleRequest toNotifyRuleRequest(NotifyParamsDTO dto, List<Integer> ruleIds) {
        NotifyRuleRequest request = new NotifyRuleRequest();
        request.setRuleId(ruleIds);
        request.setWarnType(dto.getWarnType());
        request.setStcd(dto.getStcd());
        request.setStnm(dto.getStnm());
        request.setTargetType(dto.getTargetType());
        request.setWarnLogId(dto.getWarnLogId() == null ? null : String.valueOf(dto.getWarnLogId()));
        request.setTm(dto.getTm());
        if (dto.getTriggerValue() != null) {
            request.setTriggerValue(dto.getTriggerValue().doubleValue());
        }
        if (dto.getRtValue() != null) {
            request.setRtValue(dto.getRtValue().doubleValue());
        }
        if (dto.getThresholdValue() != null) {
            request.setThresholdValue(dto.getThresholdValue().doubleValue());
        }
        request.setDuration(dto.getDuration());
        // 转换后立即自检，把缺参问题拦在进中间件之前，便于写回告警原因
        try {
            request.requireAlarmFields();
        } catch (IllegalArgumentException ex) {
            throw new IllegalStateException("组装通知请求失败：" + ex.getMessage(), ex);
        }
        return request;
    }

    /**
     * 根据告警日志发送状态判断是否已发送过。
     *
     * @param notifyParamsDTO 通知参数
     * @return true 表示已发送，应跳过
     */
    private boolean alreadySentByWarnLog(NotifyParamsDTO notifyParamsDTO) {
        Integer warnLogId = notifyParamsDTO.getWarnLogId();
        if (warnLogId == null) {
            return false;
        }
        SsWarnLog warnLog = warnLogMapper.selectById(warnLogId);
        if (warnLog == null) {
            return false;
        }
        boolean statusSent = HandleStatusEnum.SENT.getCode().equals(warnLog.getSendStatus());
        if (!statusSent) {
            return false;
        }
        String targetType = notifyParamsDTO.getTargetType();
        if (!StringUtils.isNotBlank(targetType)) {
            return true;
        }
        return targetType.equals(warnLog.getSendTargetType());
    }

    /**
     * 构建去重键。
     * <p>
     * 必须以「测站 + 报警类型 + 通知目标」为维度，禁止带 warnLogId / tm。
     * 持续超限时每轮扫描可能产生新告警记录（新 id、新 tm）；若键含 id，
     * 30 分钟去重形同虚设，会反复打扰。
     * </p>
     */
    private String buildDedupKey(NotifyParamsDTO dto) {
        return "stcd:" + safe(dto.getStcd())
                + "|warnType:" + safe(dto.getWarnType())
                + "|target:" + safe(dto.getTargetType());
    }

    /**
     * 判断指定键是否落在短时去重窗口内。
     *
     * @param key 去重键
     * @return true 表示重复，应跳过
     */
    private boolean isDuplicateInWindow(String key) {
        long now = System.currentTimeMillis();
        RECENT_SEND_CACHE.entrySet().removeIf(e -> now - e.getValue() > DEDUP_WINDOW_MS);
        Long previous = RECENT_SEND_CACHE.putIfAbsent(key, now);
        if (previous == null) {
            return false;
        }
        if (now - previous > DEDUP_WINDOW_MS) {
            RECENT_SEND_CACHE.put(key, now);
            return false;
        }
        return true;
    }

    /**
     * 空安全字符串处理。
     *
     * @param value 原始值
     * @return 非 null 字符串
     */
    private String safe(String value) {
        return value == null ? "" : value;
    }

    /**
     * 更新告警日志的发送状态与目标类型。
     *
     * @param warnLogId  告警日志 ID
     * @param sendStatus 发送状态
     * @param targetType 通知目标类型
     */
    private boolean isVoiceDispatchSuccess(NotifyResult result) {
        if (result == null || !result.isSuccess()) {
            log.info("[语音通知] 判定失败: result为空或success=false, message={}",
                    result != null ? result.getMessage() : null);
            return false;
        }
        if (result.getSuccessTargets() == null || result.getSuccessTargets().isEmpty()) {
            log.info("[语音通知] 判定失败: 无成功拨打号码, message={}", result.getMessage());
            return false;
        }
        List<String> channels = result.getSuccessChannels();
        if (channels != null && !channels.isEmpty()) {
            boolean voice = channels.stream()
                    .anyMatch(channel -> NotifyMethodEnum.VOICE_CALL.getCode().equalsIgnoreCase(channel));
            log.info("[语音通知] 渠道判定 channels={}, voice={}", channels, voice);
            return voice;
        }
        boolean voiceByMessage = result.getMessage() != null && result.getMessage().contains("语音");
        log.info("[语音通知] 旧版中间件回退判定 message={}, voiceByMessage={}", result.getMessage(), voiceByMessage);
        return voiceByMessage;
    }

    private String buildManualVoiceFailureMessage(NotifyResult result) {
        if (result == null) {
            return "语音电话拨打失败";
        }
        if (isVoiceRouteUnavailable(result.getMessage())) {
            return "未配置语音电话路由，请在消息规则中添加「语音电话」通知方式及人员标签";
        }
        List<String> channels = result.getSuccessChannels();
        if (channels != null && channels.stream().anyMatch(channel -> NotifyMethodEnum.SMS.getCode().equalsIgnoreCase(channel))) {
            return "仅发送了短信，未实际拨打语音电话，请在消息规则中配置「语音电话」通知方式";
        }
        if (StringUtils.isNotBlank(result.getMessage())) {
            return result.getMessage();
        }
        return "语音电话拨打失败，请检查人员手机号及阿里云语音配置";
    }

    private boolean isVoiceRouteUnavailable(String message) {
        if (!StringUtils.isNotBlank(message)) {
            return false;
        }
        return message.contains("未配置「语音电话通知」路由")
                || message.contains("未匹配到可发送的「语音电话通知」路由")
                || message.contains("未匹配到可发送的通知路由")
                || message.contains("通知规则中未配置可用的通知路由");
    }

    private void updateWarnLogStatusIfPresent(Integer warnLogId, String sendStatus, String targetType) {
        if (HandleStatusEnum.SENT.getCode().equalsIgnoreCase(sendStatus)) {
            markNotifySuccess(warnLogId, targetType);
        } else {
            markNotifyFailed(warnLogId, targetType, null);
        }
    }

    private void markNotifySuccess(Integer warnLogId, String targetType) {
        if (warnLogId == null) {
            return;
        }
        warnLogService.updateSendResult(warnLogId, HandleStatusEnum.SENT.getCode(), targetType, null);
    }

    private void markNotifyFailed(Integer warnLogId, String targetType, String failReason) {
        if (warnLogId == null) {
            return;
        }
        warnLogService.updateSendResult(warnLogId, HandleStatusEnum.FAILED.getCode(), targetType, failReason);
    }
}
