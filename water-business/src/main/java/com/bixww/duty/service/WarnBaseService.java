package com.bixww.duty.service;

import com.bixww.duty.dto.NotifyParamsDTO;
import com.bixww.duty.dto.NotifyResponseDTO;
import com.bixww.duty.mapper.SsWarnLogMapper;
import com.bixww.duty.model.SsWarnLog;
import com.bixww.xcommon.constants.HandleStatusEnum;
import com.bixww.xcommon.constants.NotifyScopeEnum;
import com.bixww.xcommon.constants.WarnTypeEnum;
import com.bixww.xcommon.util.DateUtils;
import com.bixww.xcommon.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 告警检测服务基类（替代 SparkBaseService）
 * 使用 MyBatis-Plus + 原生 SQL 替代 Spark DataFrame 操作
 * 去重使用 INSERT ... ON CONFLICT DO NOTHING，无需 Spark LEFT ANTI JOIN
 */
public abstract class WarnBaseService {
    private static final Logger logger = LoggerFactory.getLogger(WarnBaseService.class);

    @Autowired
    private SsWarnNotifyService ssWarnNotifyService;
    @Autowired
    private SsWarnLogService ssWarnLogService;
    @Autowired
    private SsWarnLogMapper ssWarnLogMapper;

    /**
     * 模板方法：执行检测 → 保存去重 → 发送通知
     */
    public void execute() {
        try {
            logger.info("开始执行 {} ...", getClass().getSimpleName());
            long start = System.currentTimeMillis();

            List<SsWarnLog> warnings = detect();

            if (warnings != null && !warnings.isEmpty()) {
                saveUniqueWarnings(warnings);
            } else {
                logger.info("{} 未检测到告警", getClass().getSimpleName());
            }

            logger.info("{} 执行完成，耗时 {}ms", getClass().getSimpleName(), System.currentTimeMillis() - start);
        } catch (Exception e) {
            logger.error("{} 执行失败", getClass().getSimpleName(), e);
        }
    }

    /**
     * 去重保存告警记录，使用 INSERT ... ON CONFLICT DO NOTHING 替代 Spark 去重链。
     * <p>仅对新插入的告警发起通知；冲突表示同数据帧已处理过，跳过（不做补发）。</p>
     */
    protected void saveUniqueWarnings(List<SsWarnLog> warnings) {
        if (warnings == null || warnings.isEmpty()) {
            return;
        }

        // 标准化时间精度到秒，避免同一业务时间因纳秒差异写入重复记录
        for (SsWarnLog warnLog : warnings) {
            if (warnLog != null && warnLog.getTm() != null) {
                warnLog.setTm(warnLog.getTm().withNano(0));
            }
        }

        int inserted = 0;
        for (SsWarnLog warnLog : warnings) {
            try {
                if (warnLog.getTriggerTime() == null) {
                    warnLog.setTriggerTime(LocalDateTime.now());
                }
                if (warnLog.getSendStatus() == null) {
                    warnLog.setSendStatus("0");
                }
                if (warnLog.getHandleStatus() == null) {
                    warnLog.setHandleStatus("0");
                }

                int rows = ssWarnLogMapper.insertIgnore(warnLog);
                if (rows <= 0) {
                    logger.info("命中重复告警，跳过写入：stcd={}, warnType={}, tm={}",
                            warnLog.getStcd(), warnLog.getWarnType(), warnLog.getTm());
                    continue;
                }
                inserted++;

                String notReadyReason = notReadyForNotifyReason(warnLog);
                if (notReadyReason != null) {
                    logger.error("告警字段不完整，跳过通知。id={}, reason={}", warnLog.getId(), notReadyReason);
                    ssWarnLogService.updateSendResult(warnLog.getId(),
                            HandleStatusEnum.FAILED.getCode(), null, notReadyReason);
                    continue;
                }

                try {
                    NotifyParamsDTO dto = new NotifyParamsDTO();
                    dto.setWarnLogId(warnLog.getId());
                    dto.setStcd(warnLog.getStcd());
                    dto.setStnm(warnLog.getStnm());
                    dto.setWarnType(warnLog.getWarnType());
                    dto.setTriggerValue(warnLog.getTriggerValue());
                    dto.setThresholdValue(warnLog.getThresholdValue());
                    dto.setRtValue(warnLog.getRtValue());
                    dto.setDuration(warnLog.getDuration());
                    dto.setTargetType(NotifyScopeEnum.INTERNAL.getCode());
                    dto.setTm(DateUtils.convert(warnLog.getTm()));
                    logger.info("开始发送通知：{}", dto);
                    NotifyResponseDTO notifyResponseDTO = ssWarnNotifyService.send(dto);
                    logger.info("收到通知响应：{}", notifyResponseDTO);
                } catch (Exception ex) {
                    logger.error("发送通知出错！stcd={}, warnType={}", warnLog.getStcd(), warnLog.getWarnType(), ex);
                    ssWarnLogService.updateSendResult(warnLog.getId(),
                            HandleStatusEnum.FAILED.getCode(),
                            NotifyScopeEnum.INTERNAL.getCode(),
                            "发送通知异常：" + ex.getMessage());
                }
            } catch (Exception ex) {
                logger.error("保存报警日志出错！stcd={}, warnType={}", warnLog.getStcd(), warnLog.getWarnType(), ex);
            }
        }
        logger.info("成功写入 {} 条告警数据（共 {} 条）", inserted, warnings.size());
    }

    /**
     * @return null 表示可发送；非 null 为不可发送原因
     */
    private String notReadyForNotifyReason(SsWarnLog warnLog) {
        if (!StringUtils.isNotBlank(warnLog.getStcd()) || !StringUtils.isNotBlank(warnLog.getStnm())) {
            return "告警缺少测站编码或名称，无法发送通知";
        }
        if (warnLog.getTm() == null) {
            return "告警缺少监测时间，无法发送通知";
        }
        if (!WarnTypeEnum.requiresMeasuredAndThreshold(warnLog.getWarnType())) {
            return null;
        }
        if (warnLog.getThresholdValue() == null) {
            return "告警缺少阈值，无法发送通知（请检查配置的超限阈值 thresholdMin）";
        }
        if (warnLog.getTriggerValue() == null && warnLog.getRtValue() == null) {
            return "告警缺少实测值，无法发送通知";
        }
        return null;
    }

    /**
     * 子类实现：执行告警检测逻辑，返回检测到的告警列表
     */
    protected abstract List<SsWarnLog> detect();
}
