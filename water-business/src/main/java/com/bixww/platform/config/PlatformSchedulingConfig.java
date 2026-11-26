package com.bixww.platform.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@ConditionalOnProperty(name = "platform.jobs.enabled", havingValue = "true")
@EnableScheduling
public class PlatformSchedulingConfig {
}
