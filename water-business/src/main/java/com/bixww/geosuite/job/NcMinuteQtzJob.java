package com.bixww.geosuite.job;

import com.bixww.geosuite.service.NcMinuteJobService;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.JobExecutionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.quartz.QuartzJobBean;

//未来3小时分钟级预报
@DisallowConcurrentExecution //禁止同一个作业（Job）实例的并发执行
public class NcMinuteQtzJob extends QuartzJobBean {


    final Logger log = LoggerFactory.getLogger(NcMinuteQtzJob.class);
    @Autowired
    private NcMinuteJobService ncMinuteJobService;

    @Override
    protected void executeInternal(JobExecutionContext jobExecutionContext) {
        try {
            log.info("[nc-tif-png] 分钟级 主线程 定时任务开始执行");
            ncMinuteJobService.startAsync(null);
            log.info("[nc-tif-png] 分钟级 主线程 定时任务继续其他任务");
        }catch (Exception ex) {
            log.error("[nc-tif-png] 分钟级 主线程 数据生成出错！" + ex.getMessage());
            ex.printStackTrace();
        }
    }
}