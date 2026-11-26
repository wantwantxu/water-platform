package com.bixww.notify.voicecall.config;

import com.aliyun.dyvmsapi20170525.Client;
import com.aliyun.teaopenapi.models.Config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AliyunVoiceClientConfig {

    @Bean
    public Client aliyunDyvmsClient(AliyunVoiceProperties properties) throws Exception {
        Config cfg = new Config()
                .setAccessKeyId(properties.getAccessKeyId())
                .setAccessKeySecret(properties.getAccessKeySecret())
                .setEndpoint(properties.getCallendpoint()); // 从配置注入
        return new Client(cfg);
    }
}
