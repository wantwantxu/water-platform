package com.bixww.notify.sms4j.service.impl;

import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.bixww.notify.api.v1.config.NotifyMethodEnum;
import com.bixww.notify.api.v1.dto.NotifyResult;
import com.bixww.notify.api.v1.dto.NotifyRuleRequest;
import com.bixww.notify.api.v1.dto.NotifyTplParams;
import com.bixww.notify.sms4j.service.WechatWorkService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/**
 * 企业微信群机器人通知发送。
 * <p>
 * targetList 为渠道账号配置（ss_config_channel_account）中启用的企业微信群 webhook URL 列表。
 * 逐个向 webhook POST 企业微信群机器人消息体。
 * </p>
 */
@Service
public class WechatWorkServiceImpl implements WechatWorkService {
    private static final Logger log = LoggerFactory.getLogger(WechatWorkServiceImpl.class);

    @Override
    public NotifyResult send(String templateId, List<String> targetList, NotifyRuleRequest params) {
        NotifyResult result = new NotifyResult();
        result.setTimestamp(System.currentTimeMillis());
        result.setTaskId(UUID.randomUUID().toString());

        String content = buildContent(templateId, params);
        if (content == null) {
            result.setSuccess(false);
            result.setMessage("企业微信通知文案渲染失败");
            return result;
        }

        for (String webhook : targetList) {
            try {
                JSONObject body = new JSONObject();
                body.set("msgtype", "text");
                JSONObject text = new JSONObject();
                text.set("content", content);
                body.set("text", text);

                String resp = HttpRequest.post(webhook)
                        .body(body.toString())
                        .execute()
                        .body();

                // 企业微信成功返回 {"errcode":0}
                JSONObject respJson = JSONUtil.parseObj(resp);
                if (respJson.getInt("errcode", -1) == 0) {
                    result.getSuccessTargets().add(webhook);
                    log.info("企业微信群消息发送成功: {}", webhook);
                } else {
                    result.getFailedTargets().add(webhook);
                    log.error("企业微信群消息发送失败: webhook={}, response={}", webhook, resp);
                }
            } catch (Exception e) {
                log.error("企业微信群消息发送异常: webhook={}, err={}", webhook, e.getMessage(), e);
                result.getFailedTargets().add(webhook);
            }
        }

        if (result.getFailedTargets().isEmpty()) {
            result.setSuccess(true);
            result.setMessage("企业微信群消息全部发送成功");
        } else if (result.getSuccessTargets().isEmpty()) {
            result.setSuccess(false);
            result.setMessage("企业微信群消息全部发送失败");
        } else {
            result.setSuccess(false);
            result.setMessage("企业微信群消息部分发送成功，失败：" + result.getFailedTargets());
        }
        return result;
    }

    /** 渲染通知文案（复用 notify-message.yml oa 模板） */
    public String buildContent(String tpl, NotifyTplParams params) {
        if (tpl == null) {
            return null;
        }
        params.requireAlarmFields();
        String content = tpl
                .replace("${stnm}", params.getStnm())
                .replace("${stcd}", params.getStcd())
                .replace("${tm}", params.getTm());
        if (params.requiresMeasuredAndThreshold()) {
            Double measured = params.resolveMeasuredValue();
            Double rt = params.getRtValue() != null ? params.getRtValue() : measured;
            content = content
                    .replace("${threshold}", String.valueOf(params.getThresholdValue()))
                    .replace("${rtValue}", String.valueOf(rt))
                    .replace("${value}", String.valueOf(measured));
        }
        return content;
    }
}
