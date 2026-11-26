package com.bixww.duty.job;

import com.bixww.duty.service.WarnBaseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 告警检测调度器（替代 SparkJobScheduler）
 * 使用 Spring @Scheduled 替代 TaskScheduler，无需 Spark 依赖
 */
@Component
@ConditionalOnExpression("${platform.jobs.enabled:false} && ${platform.jobs.duty-warning.enabled:false}")
public class WarnJobScheduler {
    private static final Logger logger = LoggerFactory.getLogger(WarnJobScheduler.class);

    @Autowired
    private List<WarnBaseService> warnServices;

    /**
     * 固定5分钟间隔执行所有告警检测任务
     */
    @Scheduled(fixedDelay = 5 * 60 * 1000)
    public void scheduleWarnJobs() {
        logger.info("========== 告警检测调度开始 ==========");
        long start = System.currentTimeMillis();

        for (WarnBaseService service : warnServices) {
            try {
                service.execute();
            } catch (Exception e) {
                logger.error("告警检测执行失败: {}", service.getClass().getSimpleName(), e);
            }
        }

        logger.info("========== 告警检测调度完成，耗时 {}ms ==========", System.currentTimeMillis() - start);
    }
}
