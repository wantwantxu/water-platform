package com.bixww.notify.sms4j.service.impl;

import cn.hutool.core.codec.Base64;
import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.bixww.notify.api.v1.config.NotifyMethodEnum;
import com.bixww.notify.api.v1.dto.NotifyResult;
import com.bixww.notify.api.v1.dto.NotifyTplParams;
import com.bixww.notify.notifyRule.model.SsConfigChannelAccount;
import com.bixww.notify.notifyRule.service.SsConfigChannelAccountService;
import com.bixww.notify.sms4j.service.DingdingService;
import com.bixww.xcommon.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

/**
 * 钉钉群机器人通知发送。
 * <p>
 * targetList 为渠道账号配置（ss_config_channel_account）中启用的钉钉群 webhook URL 列表。
 * 逐个向 webhook POST 钉钉机器人消息体；若账号配置了加签 secret，计算 timestamp/sign 拼到 URL。
 * 若账号配置了自定义关键词 keyword，发送正文会自动包含该关键词（钉钉安全设置要求）。
 * </p>
 */
@Service
public class DingdingServiceImpl implements DingdingService {
    private static final Logger log = LoggerFactory.getLogger(DingdingServiceImpl.class);

    @Autowired
    private SsConfigChannelAccountService channelAccountService;

    @Override
    public NotifyResult send(String templateId, List<String> targetList, NotifyTplParams params) {
        NotifyResult result = new NotifyResult();
        result.setTimestamp(System.currentTimeMillis());
        result.setTaskId(UUID.randomUUID().toString());

        String content = buildContent(templateId, params);
        if (content == null) {
            result.setSuccess(false);
            result.setMessage("钉钉通知文案渲染失败");
            return result;
        }

        for (String webhook : targetList) {
            try {
                SsConfigChannelAccount account = findAccount(webhook);
                String url = webhook;
                // 加签：账号配置了 secret 时计算 timestamp/sign
                String secret = account != null ? account.getSecret() : null;
                if (StringUtils.isNotBlank(secret)) {
                    long timestamp = System.currentTimeMillis();
                    String sign = sign(timestamp, secret);
                    url += (url.contains("?") ? "&" : "?")
                            + "timestamp=" + timestamp
                            + "&sign=" + URLEncoder.encode(sign, "UTF-8");
                }

                String finalContent = ensureKeyword(content, account != null ? account.getKeyword() : null);

                JSONObject body = new JSONObject();
                body.set("msgtype", "text");
                JSONObject text = new JSONObject();
                text.set("content", finalContent);
                body.set("text", text);
                // 钉钉机器人默认 @ 所有人
                JSONObject at = new JSONObject();
                at.set("isAtAll", true);
                body.set("at", at);

                String resp = HttpRequest.post(url)
                        .body(body.toString())
                        .execute()
                        .body();

                // 钉钉成功返回 {"errcode":0}
                JSONObject respJson = JSONUtil.parseObj(resp);
                if (respJson.getInt("errcode", -1) == 0) {
                    result.getSuccessTargets().add(webhook);
                    log.info("钉钉群消息发送成功: {}", webhook);
                } else {
                    result.getFailedTargets().add(webhook);
                    log.error("钉钉群消息发送失败: webhook={}, response={}", webhook, resp);
                }
            } catch (Exception e) {
                log.error("钉钉群消息发送异常: webhook={}, err={}", webhook, e.getMessage(), e);
                result.getFailedTargets().add(webhook);
            }
        }

        aggregateResult(result, "钉钉群消息");
        return result;
    }

    /** 渲染通知文案（复用 notify-message.yml oa 模板） */
    private String buildContent(String templateId, NotifyTplParams params) {
        if (templateId == null) {
            return null;
        }
        params.requireAlarmFields();
        String content = templateId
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

    /**
     * 钉钉「自定义关键词」校验：正文必须包含配置的关键词之一。
     * 已包含则原样返回；否则前置拼入关键词。
     */
    static String ensureKeyword(String content, String keyword) {
        if (!StringUtils.isNotBlank(keyword)) {
            return content;
        }
        String kw = keyword.trim();
        if (kw.isEmpty()) {
            return content;
        }
        // 支持配置多个关键词（逗号/中文逗号分隔），正文包含任一即可；都不含则拼第一个
        String[] parts = kw.split("[,，]");
        for (String part : parts) {
            String one = part == null ? "" : part.trim();
            if (!one.isEmpty() && content != null && content.contains(one)) {
                return content;
            }
        }
        String primary = parts[0] == null ? kw : parts[0].trim();
        if (primary.isEmpty()) {
            primary = kw;
        }
        return primary + " " + content;
    }

    private SsConfigChannelAccount findAccount(String webhook) {
        try {
            List<SsConfigChannelAccount> accounts = channelAccountService.listEnabled(NotifyMethodEnum.DINGDING.getCode());
            return accounts.stream()
                    .filter(a -> webhook.equals(a.getTargetAddress()))
                    .findFirst()
                    .orElse(null);
        } catch (Exception e) {
            log.warn("查询钉钉渠道账号失败: {}", e.getMessage());
            return null;
        }
    }

    /** 钉钉加签算法：HmacSHA256(timestamp + "\n" + secret) → Base64 → URLEncode */
    private String sign(long timestamp, String secret) throws Exception {
        String stringToSign = timestamp + "\n" + secret;
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        byte[] signData = mac.doFinal(stringToSign.getBytes(StandardCharsets.UTF_8));
        return Base64.encode(signData);
    }

    private void aggregateResult(NotifyResult result, String channelName) {
        if (result.getFailedTargets().isEmpty()) {
            result.setSuccess(true);
            result.setMessage(channelName + "全部发送成功");
        } else if (result.getSuccessTargets().isEmpty()) {
            result.setSuccess(false);
            result.setMessage(channelName + "全部发送失败");
        } else {
            result.setSuccess(false);
            result.setMessage(channelName + "部分发送成功，失败：" + result.getFailedTargets());
        }
    }
}
