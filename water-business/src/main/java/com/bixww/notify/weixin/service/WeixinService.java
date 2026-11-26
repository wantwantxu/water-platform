package com.bixww.notify.weixin.service;


import com.bixww.notify.api.v1.dto.NotifyResult;
import com.bixww.notify.api.v1.dto.NotifyRuleRequest;

import java.util.List;

public interface WeixinService {
    NotifyResult send(String templateId, List<String> targetList, NotifyRuleRequest notifyRuleRequest);
}
