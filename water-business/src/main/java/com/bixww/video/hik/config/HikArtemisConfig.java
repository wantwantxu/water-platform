package com.bixww.video.hik.config;

import com.hikvision.artemis.sdk.config.ArtemisConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(name = "platform.video.hik.enabled", havingValue = "true")
public class HikArtemisConfig {
    public final Logger logger = LoggerFactory.getLogger(HikArtemisConfig.class);

    public HikArtemisConfig(
            @Value("${platform.video.hik.host}") String host,
            @Value("${platform.video.hik.key}") String appKey,
            @Value("${platform.video.hik.secret}") String appSecret) {
        logger.info("海康artemis初始化，host={}", host);
        ArtemisConfig.host = host;
        ArtemisConfig.appKey = appKey;
        ArtemisConfig.appSecret = appSecret;
    }
}
