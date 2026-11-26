package com.bixww.notify.scheduler;

import com.bixww.notify.api.v1.service.NotifyEscalationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 通知升级定时调度器。
 * <p>
 * 每分钟扫描到期的待通知记录并触发下一级发送。
 * </p>
 */
@Component
@ConditionalOnExpression("${platform.jobs.enabled:false} && ${platform.jobs.notify-escalation.enabled:false}")
public class NotifyEscalationScheduler {
    private static final Logger log = LoggerFactory.getLogger(NotifyEscalationScheduler.class);

    @Autowired
    private NotifyEscalationService notifyEscalationService;

    /**
     * 处理到期的待升级通知（固定间隔 60 秒）。
     */
    @Scheduled(fixedDelay = 60000)
    public void processPendingNotifications() {
        try {
            notifyEscalationService.processDuePending();
        } catch (Exception ex) {
            log.warn("处理待通知记录失败", ex);
        }
    }
}
