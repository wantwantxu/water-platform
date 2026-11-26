package com.bixww.notify.sms4j.service;

import com.bixww.notify.api.v1.dto.NotifyResult;
import com.bixww.notify.api.v1.dto.NotifyTplParams;

import java.util.List;


public interface EmailService {
    public NotifyResult send(String templateId, List<String> targetList, NotifyTplParams params);
}
