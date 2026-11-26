package com.bixww.notify.api.v1.dto;

import java.util.Map;

public class NotifyRequest {
    private String notifyMethod;   // 通知渠道（SMS, TTS, EMAIL, DINGDING）
    private String region;           // 地区标识（如 sn, tn）
    private String templateKey;      // 模板 key（比如 HYDRO_DATA_MISSING）
    private Map<String, String> params;  // 模板参数，动态替换变量
    private String receiver;         // 接收者，手机号、邮箱或钉钉ID
    private String businessId;       // 业务标识（用于去重、幂等）
    private boolean async;           // 是否异步执行


    public String getNotifyMethod() {
        return notifyMethod;
    }

    public void setNotifyMethod(String notifyMethod) {
        this.notifyMethod = notifyMethod;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public String getTemplateKey() {
        return templateKey;
    }

    public void setTemplateKey(String templateKey) {
        this.templateKey = templateKey;
    }

    public Map<String, String> getParams() {
        return params;
    }

    public void setParams(Map<String, String> params) {
        this.params = params;
    }

    public String getReceiver() {
        return receiver;
    }

    public void setReceiver(String receiver) {
        this.receiver = receiver;
    }

    public String getBusinessId() {
        return businessId;
    }

    public void setBusinessId(String businessId) {
        this.businessId = businessId;
    }

    public boolean isAsync() {
        return async;
    }

    public void setAsync(boolean async) {
        this.async = async;
    }
}
