package com.bixww.geosuite.config;

import com.bixww.geosuite.job.NcDayHourQtzJob;
import com.bixww.geosuite.job.NcMinuteQtzJob;
import org.quartz.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnExpression("${platform.jobs.enabled:false} && ${platform.jobs.nc.enabled:false} && ${platform.nc.enabled:false}")
public class QuartzConfig {




    @Bean
    public JobDetail ncMinuteQtzJobDetail() {
        return JobBuilder.newJob(NcMinuteQtzJob.class)
                .withIdentity("ncMinuteQtzJob")
                .storeDurably()
                .build();
    }
    @Bean
    public JobDetail ncDayHourQtzJobDetail() {
        return JobBuilder.newJob(NcDayHourQtzJob.class)
                .withIdentity("ncDayHourQtzJob")
                .storeDurably()
                .build();
    }




    @Bean
    public Trigger ncMinuteQtzJobTrigger() {
        SimpleScheduleBuilder scheduleBuilder = SimpleScheduleBuilder.simpleSchedule()
                .withIntervalInMinutes(3)
                .repeatForever();

        return TriggerBuilder.newTrigger()
                .forJob(ncMinuteQtzJobDetail())
                .withIdentity("ncMinuteQtzJobTrigger")
                .withSchedule(scheduleBuilder)
                .startNow()
                .build();
    }

//    日累计每天早7点半， 晚7点半执行
    @Bean
    public Trigger ncDayHourQtzJobTrigger() {
//        测试用-开始
//        SimpleScheduleBuilder scheduleBuilder = SimpleScheduleBuilder.simpleSchedule()
//                .withIntervalInMinutes(1)
//                .repeatForever();
//        测试用-结束

        // 使用Cron表达式指定每天7:30和19:30执行
        CronScheduleBuilder scheduleBuilder = CronScheduleBuilder.cronSchedule("0 30 7,19 * * ?");


        return TriggerBuilder.newTrigger()
                .forJob(ncDayHourQtzJobDetail())  // 绑定到对应的JobDetail
                .withIdentity("ncDayHourQtzJobTrigger")
                .withSchedule(scheduleBuilder)
                .build();
    }
//    还是上面的日累计 启动后直接触发执行一次
    @Bean
    public Trigger ncOncDayHourQtzJobTrigger() {
        return TriggerBuilder.newTrigger()
                .forJob(ncDayHourQtzJobDetail())
                .withIdentity("ncOncDayHourQtzJobTrigger")
                .startNow()
                .withSchedule(SimpleScheduleBuilder.simpleSchedule()
                        .withRepeatCount(0)) // 仅执行一次
                .build();
    }
}