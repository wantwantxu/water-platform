package com.bixww.notify.sms4j.service;

import com.bixww.notify.api.v1.dto.NotifyResult;
import com.bixww.notify.api.v1.dto.NotifyRuleRequest;

import java.util.List;

public interface WechatWorkService {
    public NotifyResult send(String templateId, List<String> targetList, NotifyRuleRequest params);
}
