package com.bixww.geosuite.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@EnableAsync
@Configuration
@ConditionalOnExpression("${platform.jobs.enabled:false} && ${platform.jobs.nc.enabled:false} && ${platform.nc.enabled:false}")
public class AsyncConfig {

    @Bean(name = "ncMinuteSerialExecutor")
    public ExecutorService ncMinuteSerialExecutor() {
        return Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "NC-Minute-Serial-Worker");
            t.setDaemon(true); // 设置为守护线程，避免阻塞 JVM 退出
            return t;
        });
    }

    @Bean(name = "ncDaysSerialExecutor")
    public ExecutorService ncDaysSerialExecutor() {
        return Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "NC-days-Serial-Worker");
            t.setDaemon(true); // 设置为守护线程，避免阻塞 JVM 退出
            return t;
        });
    }
}