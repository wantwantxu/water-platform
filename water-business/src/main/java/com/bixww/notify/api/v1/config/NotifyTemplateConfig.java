package com.bixww.notify.api.v1.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@ConfigurationProperties(prefix = "platform.notify")
public class NotifyTemplateConfig {
    @Value("${platform.config.id}")
    private String configId;
    private Map<String, RegionTemplate> templates = new HashMap<>();

    /**
     * 根据通知方法获取对应的模板 Map
     * @param methodEnum 通知方式枚举（SMS/TTS/EMAIL等）
     * @return 返回模板 Map<业务ID, 模板ID>，如果不存在则返回空 Map
     */
    public Map<String, String> getTemplatesByMethod(NotifyMethodEnum methodEnum) {
        RegionTemplate regionTemplate = templates.getOrDefault(configId, new RegionTemplate());
        switch (methodEnum) {
            case SMS:
                return regionTemplate.getSms();
            case VOICE_CALL:
                return regionTemplate.getTts();
            case WECHAT:
                return regionTemplate.getWechat();
            default:
                return regionTemplate.getOa();
        }
    }

    /**
     * 根据通知方法和二级业务 ID 获取模板值
     * @param methodEnum      通知方式枚举
     * @param businessKey 二级业务 ID（如 "WATER_OVER_THRESHOLD"）
     * @return 模板值（如 "SMS_487435386"），如果不存在则返回 null
     */
    public String getTemplate(NotifyMethodEnum methodEnum, String businessKey) {
        return getTemplatesByMethod(methodEnum).get(businessKey);
    }

    /**
     * 地区模板内部类
     */
    public static class RegionTemplate {
        private Map<String, String> sms = new HashMap<>();         // 短信模板
        private Map<String, String> tts = new HashMap<>();         // 语音模板
        private Map<String, String> oa = new HashMap<>();       // 自定义模板
        private Map<String, String> wechat = new HashMap<>();  // 微信公众号模板消息ID

        public Map<String, String> getSms() {
            return sms;
        }

        public void setSms(Map<String, String> sms) {
            this.sms = sms;
        }

        public Map<String, String> getTts() {
            return tts;
        }

        public void setTts(Map<String, String> tts) {
            this.tts = tts;
        }

        public Map<String, String> getOa() {
            return oa;
        }

        public void setOa(Map<String, String> oa) {
            this.oa = oa;
        }

        public Map<String, String> getWechat() {
            return wechat;
        }

        public void setWechat(Map<String, String> wechat) {
            this.wechat = wechat;
        }
    }

    public Map<String, RegionTemplate> getTemplates() {
        return templates;
    }

    public void setTemplates(Map<String, RegionTemplate> templates) {
        this.templates = templates;
    }
}