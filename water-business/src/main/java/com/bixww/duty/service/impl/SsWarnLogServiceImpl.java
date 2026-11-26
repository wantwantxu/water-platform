package com.bixww.duty.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.bixww.duty.dao.SsWarnLogDao;
import com.bixww.duty.dto.StationWithWarnTypesDTO;
import com.bixww.duty.dto.WarnLogAndStationInfoDTO;
import com.bixww.duty.mapper.SsWarnLogMapper;
import com.bixww.duty.model.SsWarnLog;
import com.bixww.duty.query.WarnLogQuery;
import com.bixww.duty.service.SsWarnLogService;
import com.bixww.notify.api.v1.config.NotifyMethodEnum;
import com.bixww.notify.api.v1.config.NotifyTemplateConfig;
import com.bixww.xcommon.constants.HandleStatusEnum;
import com.bixww.xcommon.constants.WarnTypeEnum;
import com.bixww.xcommon.util.StringUtils;
import com.bixww.xcommon.vo.IPage;
import com.bixww.xcommon.vo.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * 告警日志服务实现。
 * <p>
 * 提供告警记录的分页查询、状态更新及统计能力。
 * </p>
 */
@Service
public class SsWarnLogServiceImpl implements SsWarnLogService {
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Autowired
    private SsWarnLogMapper mapper;
    @Autowired
    private SsWarnLogDao dao;
    @Autowired
    private NotifyTemplateConfig notifyTemplateConfig;

    /**
     * 分页查询告警日志（含测站信息）。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    @Override
    public IPage<WarnLogAndStationInfoDTO> listPage(WarnLogQuery query) {
        applyDefaultRecent24h(query);
        IPage<WarnLogAndStationInfoDTO> page = new Page<>(query.getCurrent(), query.getSize());
        IPage<WarnLogAndStationInfoDTO> result = dao.listWithStationInfo(page, query);
        List<WarnLogAndStationInfoDTO> records = result.getRecords();
        if (records != null && !records.isEmpty()) {
            for (WarnLogAndStationInfoDTO dto : records) {
                try {
                    renderWarnContent(dto);
                } catch (Exception e) {
                    // 历史脏数据（阈值/站名缺失）不应拖垮整页列表；内容标红提示即可
                    dto.setWarnContent("报警内容不完整：" + e.getMessage());
                }
            }
        }
        return result;
    }

    /**
     * 按 notify-message.yml 的 oa 模板渲染报警内容。
     * <p>
     * 与通知下发链路同源：模板 key 取 {@code warnType.toUpperCase()}（同
     * {@code NotifyMiddlewareServiceImpl} 的取模板方式），占位符替换规则同
     * {@code WechatWorkServiceImpl#buildContent}。找不到模板时直接抛异常，
     * 与下发时“模板没找到”的行为保持一致，便于发现模板缺失问题。
     * </p>
     *
     * @param dto 报警日志（含测站信息）
     */
    private void renderWarnContent(WarnLogAndStationInfoDTO dto) {
        String warnType = dto.getWarnType();
        if (!StringUtils.isNotBlank(warnType)) {
            throw new IllegalStateException("报警内容渲染失败：warnType 为空，id=" + dto.getId());
        }
        if (!StringUtils.isNotBlank(dto.getStcd()) || !StringUtils.isNotBlank(dto.getStnm())) {
            throw new IllegalStateException("报警内容渲染失败：stcd/stnm 为空，id=" + dto.getId());
        }
        Timestamp ts = dto.getTriggerTime() != null ? dto.getTriggerTime() : dto.getTm();
        if (ts == null) {
            throw new IllegalStateException("报警内容渲染失败：监测时间为空，id=" + dto.getId());
        }
        boolean needValue = WarnTypeEnum.requiresMeasuredAndThreshold(warnType);
        BigDecimal measured = null;
        BigDecimal rt = null;
        if (needValue) {
            if (dto.getThresholdValue() == null) {
                throw new IllegalStateException("报警内容渲染失败：thresholdValue 为空，id=" + dto.getId()
                        + ", stcd=" + dto.getStcd());
            }
            measured = dto.getTriggerValue() != null ? dto.getTriggerValue() : dto.getRtValue();
            if (measured == null) {
                throw new IllegalStateException("报警内容渲染失败：triggerValue/rtValue 为空，id=" + dto.getId());
            }
            rt = dto.getRtValue() != null ? dto.getRtValue() : measured;
        }
        String businessKey = warnType.toUpperCase();
        String tpl = notifyTemplateConfig.getTemplate(NotifyMethodEnum.WECHAT_WORK, businessKey);
        if (tpl == null || tpl.trim().isEmpty()) {
            throw new IllegalStateException("未找到报警内容模板: warnType=" + warnType);
        }
        String tm = DATETIME_FORMATTER.format(ts.toLocalDateTime());
        String content = tpl
                .replace("${stnm}", dto.getStnm())
                .replace("${stcd}", dto.getStcd())
                .replace("${tm}", tm);
        if (needValue) {
            content = content
                    .replace("${threshold}", dto.getThresholdValue().toPlainString())
                    .replace("${rtValue}", rt.toPlainString())
                    .replace("${value}", measured.toPlainString());
        }
        dto.setWarnContent(content);
    }

    /**
     * 更新告警处置状态。
     *
     * @param id           告警日志 ID
     * @param handleStatus 处置状态
     * @return 影响行数
     */
    @Override
    public int updateHandleStatus(Integer id, String handleStatus) {
        if (id == null || handleStatus == null) {
            throw new IllegalArgumentException("ID和处理状态不能为空");
        }

        UpdateWrapper<SsWarnLog> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", id);

        SsWarnLog entity = new SsWarnLog();
        entity.setHandleStatus(handleStatus);
        entity.setHandleTime(LocalDateTime.now());

        return mapper.update(entity, updateWrapper);
    }

    /**
     * 更新告警通知发送状态。
     *
     * @param id         告警日志 ID
     * @param sendStaus  发送状态
     * @return 影响行数
     */
    @Override
    public int updateSendStatus(Integer id, String sendStaus) {
        if (id == null || sendStaus == null) {
            throw new IllegalArgumentException("ID和发送状态不能为空");
        }

        UpdateWrapper<SsWarnLog> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", id);

        SsWarnLog entity = new SsWarnLog();
        entity.setSendStatus(sendStaus);
        entity.setHandleTime(LocalDateTime.now());

        return mapper.update(entity, updateWrapper);
    }

    /**
     * 更新告警通知发送状态及目标类型。
     *
     * @param id             告警日志 ID
     * @param sendStaus      发送状态
     * @param sendTargetType 通知目标类型（对内/对外等）
     * @return 影响行数
     */
    @Override
    public int updateSendStatusAndTargetType(Integer id, String sendStaus, String sendTargetType) {
        return updateSendResult(id, sendStaus, sendTargetType, null);
    }

    @Override
    public int updateSendResult(Integer id, String sendStatus, String sendTargetType, String failReason) {
        if (id == null || sendStatus == null) {
            throw new IllegalArgumentException("ID和发送状态不能为空");
        }

        UpdateWrapper<SsWarnLog> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", id);
        updateWrapper.set("send_status", sendStatus);
        updateWrapper.set("handle_time", LocalDateTime.now());
        if (sendTargetType != null) {
            updateWrapper.set("send_target_type", sendTargetType);
        }
        // 成功清空原因；失败写入原因（截断避免超长）
        if (HandleStatusEnum.SENT.getCode().equalsIgnoreCase(sendStatus)) {
            updateWrapper.set("notify_fail_reason", null);
        } else if (failReason != null) {
            String reason = failReason.trim();
            if (reason.length() > 1000) {
                reason = reason.substring(0, 1000);
            }
            updateWrapper.set("notify_fail_reason", reason);
        }

        return mapper.update(null, updateWrapper);
    }

    /**
     * 新增单条告警日志。
     *
     * @param ssWarnLog 告警实体
     */
    @Override
    public void save(SsWarnLog ssWarnLog) {
        mapper.insert(ssWarnLog);
    }

    /**
     * 批量新增告警日志。
     *
     * @param list 告警实体列表
     */
    @Override
    public void saveAll(List<SsWarnLog> list) {
        dao.batchInsert(list);
    }

    /**
     * 按告警类型统计数量。
     *
     * @param query 查询条件（未传时间时默认近 24 小时）
     * @return 统计结果
     */
    @Override
    public List<Map<String, Object>> listCountByWarnType(WarnLogQuery query) {
        applyDefaultRecent24h(query);
        return dao.listCountByWarnType(query);
    }

    /**
     * 按告警类型和测站统计数量。
     *
     * @param query 查询条件（未传时间时默认近 24 小时）
     * @return 统计结果
     */
    @Override
    public List<Map<String, Object>> listWarnCountByTypeAndStation(WarnLogQuery query) {
        applyDefaultRecent24h(query);
        return dao.listWarnCountByTypeAndStation(query);
    }

    /**
     * 查询各测站及其关联的告警类型列表。
     *
     * @param query 查询条件（未传时间时默认近 24 小时）
     * @return 测站告警类型列表
     */
    @Override
    public List<StationWithWarnTypesDTO> listStationsWithWarnTypes(WarnLogQuery query) {
        applyDefaultRecent24h(query);
        return dao.listStationsWithWarnTypes(query);
    }

    /**
     * 未指定时间范围时，默认查询近 24 小时。
     *
     * @param query 查询条件
     */
    private void applyDefaultRecent24h(WarnLogQuery query) {
        if (query == null) {
            return;
        }
        normalizeDateParams(query);
        boolean hasStart = query.getStartDate() != null && !query.getStartDate().trim().isEmpty();
        boolean hasEnd = query.getEndDate() != null && !query.getEndDate().trim().isEmpty();
        if (!hasStart && !hasEnd) {
            LocalDateTime end = LocalDateTime.now();
            LocalDateTime start = end.minusHours(24);
            query.setStartDate(start.format(DATETIME_FORMATTER));
            query.setEndDate(end.format(DATETIME_FORMATTER));
        }
    }

    /**
     * 规范化日期参数格式。
     *
     * @param query 查询条件
     */
    private void normalizeDateParams(WarnLogQuery query) {
        if (query.getStartDate() != null) {
            query.setStartDate(normalizeDateText(query.getStartDate()));
        }
        if (query.getEndDate() != null) {
            query.setEndDate(normalizeDateText(query.getEndDate()));
        }
    }

    /**
     * 将 URL 编码或 ISO 格式的时间文本转为查询可用格式。
     *
     * @param raw 原始时间文本
     * @return 规范化后的时间文本
     */
    private String normalizeDateText(String raw) {
        if (raw == null) {
            return null;
        }
        return raw.trim().replace('+', ' ').replace('T', ' ');
    }
}
