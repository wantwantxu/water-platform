package com.bixww.notify.voicecall.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "platform.aliyun")
public class AliyunVoiceProperties {
    private String accessKeyId;
    private String accessKeySecret;
    private String callendpoint; // 建议从配置中读取

    public String getAccessKeyId() {
        return accessKeyId;
    }

    public void setAccessKeyId(String accessKeyId) {
        this.accessKeyId = accessKeyId;
    }

    public String getAccessKeySecret() {
        return accessKeySecret;
    }

    public void setAccessKeySecret(String accessKeySecret) {
        this.accessKeySecret = accessKeySecret;
    }

    public String getCallendpoint() {
        return callendpoint;
    }

    public void setCallendpoint(String callendpoint) {
        this.callendpoint = callendpoint;
    }
}
