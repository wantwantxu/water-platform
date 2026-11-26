package com.bixww.notify.sms4j.service;

import com.bixww.notify.api.v1.dto.NotifyResult;
import com.bixww.notify.api.v1.dto.NotifyRuleRequest;
import com.bixww.notify.api.v1.dto.NotifyTplParams;

import java.util.List;

public interface SmsService {
    public NotifyResult send(String templateId, List<String> targets, NotifyRuleRequest request);
}
