package com.bixww.notify.api.v1.service;

import com.bixww.notify.api.v1.dto.NotifyResult;
import com.bixww.notify.api.v1.dto.NotifyRuleRequest;

/**
 * 通知中间件服务接口。
 * <p>
 * 按通知规则路由解析模板与接收人，分发至各通知渠道。
 * </p>
 */
public interface NotifyMiddlewareService {

    /**
     * 基于通知规则发送指定级别的通知。
     *
     * @param request 通知规则请求（含规则 ID、告警类型、发送级别等）
     * @return 发送结果
     */
    NotifyResult sendNotifyByRule(NotifyRuleRequest request);
}
