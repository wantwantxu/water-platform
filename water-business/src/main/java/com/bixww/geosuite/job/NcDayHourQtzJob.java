package com.bixww.geosuite.job;

import com.bixww.geosuite.service.NcDaysHourJobService;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.JobExecutionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.quartz.QuartzJobBean;

@DisallowConcurrentExecution //禁止同一个作业（Job）实例的并发执行
public class NcDayHourQtzJob extends QuartzJobBean {

    final Logger log = LoggerFactory.getLogger(NcDayHourQtzJob.class);
    @Autowired
    private NcDaysHourJobService ncDaysHourJobService;

    @Override
    protected void executeInternal(JobExecutionContext jobExecutionContext) {
        try {
            log.info("[nc-sum-days] 日过程累计 主线程 定时任务开始执行");
            ncDaysHourJobService.startAsync(null);
            log.info("[nc-sum-days] 日过程累计 主线程 定时任务线程继续其他任务");
        }catch (Exception ex) {
            log.error("[nc-sum-days] 日过程累计 主线程 数据生成出错！" + ex.getMessage());
            ex.printStackTrace();
        }
    }
}