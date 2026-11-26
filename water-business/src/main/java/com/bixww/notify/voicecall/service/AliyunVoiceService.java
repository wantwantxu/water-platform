package com.bixww.notify.voicecall.service;


import com.bixww.notify.api.v1.dto.NotifyResult;
import com.bixww.notify.api.v1.dto.NotifyRuleRequest;

import java.util.List;

public interface AliyunVoiceService {
    public String send(String ttsCode, String calledNumber, NotifyRuleRequest notifyRuleRequest) throws Exception;
    public NotifyResult send(String ttsCode, List<String> calledNumber, NotifyRuleRequest notifyRuleRequest);
}
