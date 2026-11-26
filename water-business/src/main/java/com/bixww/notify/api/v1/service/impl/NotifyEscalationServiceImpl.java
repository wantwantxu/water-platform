package com.bixww.notify.api.v1.service.impl;

import com.bixww.notify.api.v1.dto.NotifyResult;
import com.bixww.notify.api.v1.dto.NotifyRuleRequest;
import com.bixww.notify.api.v1.service.NotifyEscalationService;
import com.bixww.notify.api.v1.service.NotifyMiddlewareService;
import com.bixww.notify.notifyRule.dto.ConfigNotifyRuleAndRouteDTO;
import com.bixww.notify.notifyRule.dto.ConfigNotifyRuleRouteDTO;
import com.bixww.notify.notifyRule.service.SsConfigNotifyRuleService;
import com.bixww.notify.sendLog.config.NotifySendStatusEnum;
import com.bixww.notify.sendLog.model.SsNotifySendLog;
import com.bixww.notify.sendLog.service.SsNotifySendLogService;
import com.bixww.xcommon.constants.StatusEnum;
import com.bixww.xcommon.util.JsonUtils;
import com.bixww.xcommon.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 通知升级调度服务实现。
 * <p>
 * 当前级别发送成功后，按规则配置的等待时间创建下一级待通知记录；
 * 定时任务到期后直接发送，不反查业务系统。
 * </p>
 */
@Service
public class NotifyEscalationServiceImpl implements NotifyEscalationService {
    private static final Logger log = LoggerFactory.getLogger(NotifyEscalationServiceImpl.class);
    /** 未配置升级等待时间时的默认值（分钟） */
    private static final int DEFAULT_ESCALATION_MINUTES = 10;

    @Autowired
    private SsConfigNotifyRuleService notifyRuleService;
    @Autowired
    private SsNotifySendLogService notifySendLogService;
    @Autowired
    @Lazy
    private NotifyMiddlewareService notifyMiddlewareService;

    /**
     * 为每个规则创建下一级待通知记录。
     *
     * @param request   通知请求（含 warnLogId）
     * @param sentLevel 刚发送成功的级别
     */
    @Override
    public void scheduleNextLevel(NotifyRuleRequest request, int sentLevel) {
        if (request == null || !StringUtils.isNotBlank(request.getWarnLogId()) || request.getRuleId() == null) {
            return;
        }
        for (Integer ruleId : request.getRuleId()) {
            createPendingRecordIfNeeded(request, ruleId, sentLevel);
        }
    }

    /**
     * 处理所有到期的待通知记录。
     */
    @Override
    public void processDuePending() {
        List<SsNotifySendLog> dueList = notifySendLogService.listDuePending(50);
        for (SsNotifySendLog pending : dueList) {
            processPendingRecord(pending);
        }
    }

    /**
     * 取消指定告警下的所有待通知记录。
     *
     * @param warnLogId 告警日志 ID
     * @return 取消条数
     */
    @Override
    public int cancelPendingByWarnLogId(Integer warnLogId) {
        return notifySendLogService.cancelPendingByWarnLogId(warnLogId);
    }

    /**
     * 取消单条待通知记录。
     *
     * @param pendingId 待通知记录 ID
     * @return 取消条数
     */
    @Override
    public int cancelPending(Integer pendingId) {
        return notifySendLogService.cancelPending(pendingId);
    }

    /**
     * 执行单条到期待通知：发送对应级别通知，成功后继续调度下一级。
     *
     * @param pending 待通知记录
     */
    private void processPendingRecord(SsNotifySendLog pending) {
        NotifyRuleRequest request = JsonUtils.jsonToObj(pending.getParams(), NotifyRuleRequest.class);
        if (request == null || pending.getNotifyLevel() == null || pending.getNotifyRuleId() == null) {
            notifySendLogService.cancelPending(pending.getId());
            return;
        }

        request.setSendLevel(pending.getNotifyLevel());
        request.setRuleId(Collections.singletonList(pending.getNotifyRuleId()));
        try {
            NotifyResult result = notifyMiddlewareService.sendNotifyByRule(request);
            SsNotifySendLog update = new SsNotifySendLog();
            update.setId(pending.getId());
            update.setSendStatus(result.isSuccess() ? StatusEnum.SUCCESS.getCode() : StatusEnum.FAILURE.getCode());
            update.setSendTime(LocalDateTime.now());
            update.setResponse(result.getMessage());
            notifySendLogService.update(update);

            if (result.isSuccess()) {
                scheduleNextLevel(request, pending.getNotifyLevel());
            }
        } catch (Exception ex) {
            log.warn("执行待通知记录失败 id={}", pending.getId(), ex);
            SsNotifySendLog update = new SsNotifySendLog();
            update.setId(pending.getId());
            update.setSendStatus(StatusEnum.FAILURE.getCode());
            update.setSendTime(LocalDateTime.now());
            update.setResponse(ex.getMessage());
            notifySendLogService.update(update);
        }
    }

    /**
     * 若存在更高级别，则写入待通知记录。
     *
     * @param request   通知请求
     * @param ruleId    通知规则 ID
     * @param sentLevel 已发送级别
     */
    private void createPendingRecordIfNeeded(NotifyRuleRequest request, Integer ruleId, int sentLevel) {
        List<ConfigNotifyRuleRouteDTO> routes = loadRoutes(ruleId, request.getTargetType());
        List<Integer> levels = distinctSortedLevels(routes);
        int nextLevel = resolveNextLevel(levels, sentLevel);
        if (nextLevel <= 0) {
            return;
        }

        Integer warnLogId = parseWarnLogId(request.getWarnLogId());
        if (warnLogId != null) {
            notifySendLogService.cancelPendingByWarnLogIdAndRuleId(warnLogId, ruleId);
        }

        int waitMinutes = resolveEscalationMinutes(routes, sentLevel);
        NotifyRuleRequest pendingRequest = copyRequest(request, Collections.singletonList(ruleId));

        SsNotifySendLog pending = new SsNotifySendLog();
        pending.setSendStatus(NotifySendStatusEnum.PENDING);
        pending.setPlannedSendTime(LocalDateTime.now().plusMinutes(waitMinutes));
        pending.setNotifyLevel(nextLevel);
        pending.setNotifyRuleId(ruleId);
        pending.setBusinessId(request.getWarnLogId());
        pending.setBusinessKey(request.getWarnType());
        pending.setTargetType(request.getTargetType());
        pending.setTarget(request.getStnm());
        pending.setNotifyMethod("SCHEDULED");
        pending.setTemplateKey("ESCALATION");
        pending.setParams(JsonUtils.objToJson(pendingRequest));
        pending.setComments("待发送第" + nextLevel + "级通知");
        pending.setCreateTime(LocalDateTime.now());
        notifySendLogService.save(pending);
        log.info("已生成待通知记录 warnLogId={}, ruleId={}, nextLevel={}, plannedAt={}",
                request.getWarnLogId(), ruleId, nextLevel, pending.getPlannedSendTime());
    }

    /**
     * 复制通知请求（仅保留发送所需字段）。
     *
     * @param source  原始请求
     * @param ruleIds 规则 ID 列表
     * @return 新请求对象
     */
    private NotifyRuleRequest copyRequest(NotifyRuleRequest source, List<Integer> ruleIds) {
        NotifyRuleRequest request = new NotifyRuleRequest();
        request.setRuleId(ruleIds);
        request.setWarnType(source.getWarnType());
        request.setStcd(source.getStcd());
        request.setStnm(source.getStnm());
        request.setTargetType(source.getTargetType());
        request.setWarnLogId(source.getWarnLogId());
        request.setTm(source.getTm());
        request.setTriggerValue(source.getTriggerValue());
        request.setRtValue(source.getRtValue());
        request.setThresholdValue(source.getThresholdValue());
        request.setDuration(source.getDuration());
        return request;
    }

    /**
     * 加载指定规则的路由配置。
     *
     * @param ruleId     规则 ID
     * @param targetType 目标类型
     * @return 路由列表
     */
    private List<ConfigNotifyRuleRouteDTO> loadRoutes(Integer ruleId, String targetType) {
        List<ConfigNotifyRuleAndRouteDTO> rules = notifyRuleService.listRelRoute(Collections.singletonList(ruleId), targetType);
        if (rules == null || rules.isEmpty()) {
            return Collections.emptyList();
        }
        List<ConfigNotifyRuleRouteDTO> routes = rules.get(0).getRelNotifyRuleRoutes();
        return routes == null ? Collections.emptyList() : routes;
    }

    /**
     * 提取去重排序后的级别列表。
     *
     * @param routes 路由列表
     * @return 升序级别列表
     */
    private List<Integer> distinctSortedLevels(List<ConfigNotifyRuleRouteDTO> routes) {
        return routes.stream()
                .map(ConfigNotifyRuleRouteDTO::getLevel)
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    /**
     * 解析当前级别之后的下一级别。
     *
     * @param levels       升序级别列表
     * @param currentLevel 当前级别
     * @return 下一级别，不存在时返回 -1
     */
    private int resolveNextLevel(List<Integer> levels, int currentLevel) {
        for (Integer level : levels) {
            if (level > currentLevel) {
                return level;
            }
        }
        return -1;
    }

    /**
     * 解析当前级别的升级等待时间（分钟）。
     *
     * @param routes 路由列表
     * @param level  当前级别
     * @return 等待分钟数
     */
    private int resolveEscalationMinutes(List<ConfigNotifyRuleRouteDTO> routes, int level) {
        return routes.stream()
                .filter(route -> route.getLevel() != null && route.getLevel() == level)
                .map(ConfigNotifyRuleRouteDTO::getEscalationMinutes)
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .filter(minutes -> minutes > 0)
                .findFirst()
                .orElse(DEFAULT_ESCALATION_MINUTES);
    }

    /**
     * 将业务 ID 字符串解析为整数。
     *
     * @param warnLogId 告警日志 ID 字符串
     * @return 整数 ID，解析失败返回 null
     */
    private Integer parseWarnLogId(String warnLogId) {
        if (!StringUtils.isNotBlank(warnLogId)) {
            return null;
        }
        try {
            return Integer.valueOf(warnLogId.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
