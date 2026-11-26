package com.bixww.notify.sms4j.service.impl;

import com.bixww.notify.api.v1.config.NotifyMethodEnum;
import com.bixww.notify.api.v1.config.PlatformEnum;
import com.bixww.notify.api.v1.dto.NotifyResult;
import com.bixww.notify.api.v1.dto.NotifyRuleRequest;
import com.bixww.notify.sendLog.dto.NotifyTarget;
import com.bixww.notify.sendLog.model.SsNotifySendLog;
import com.bixww.notify.sendLog.service.SsNotifySendLogService;
import com.bixww.notify.sms4j.service.SmsService;
import com.bixww.xcommon.constants.StatusEnum;
import com.bixww.xcommon.constants.WarnTypeEnum;
import com.bixww.xcommon.util.JsonUtils;
import lombok.RequiredArgsConstructor;
import org.dromara.sms4j.api.SmsBlend;
import org.dromara.sms4j.api.entity.SmsResponse;
import org.dromara.sms4j.core.factory.SmsFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SmsServiceImpl implements SmsService {
    private static final int RESPONSE_MAX_LEN = 900;

    @Autowired
    private SsNotifySendLogService ssNotifySendLogService;
    @Value("${platform.config.id}")
    private String configId;
    private final Logger log = LoggerFactory.getLogger(SmsServiceImpl.class);

    @Override
    public NotifyResult send(String templateId, List<String> targets, NotifyRuleRequest params) {
        NotifyResult result = new NotifyResult();
        result.setTimestamp(System.currentTimeMillis());
        result.setTaskId(UUID.randomUUID().toString());

        if (templateId == null) {
            result.setSuccess(false);
            result.setMessage("模板未找到: key=" + templateId);
            return result;
        }

        LinkedHashMap<String, String> paramMap;
        try {
            // 阿里云短信模板变量；缺报类无实测/阈值，禁止抹空或占位
            params.requireAlarmFields();
            paramMap = buildParamMap(params);
        } catch (Exception e) {
            log.error("短信参数校验/组装失败 warnLogId={}, templateId={}, error={}",
                    params.getWarnLogId(), templateId, e.getMessage(), e);
            result.setSuccess(false);
            result.setMessage("短信参数错误：" + e.getMessage());
            return result;
        }

        SmsBlend smsBlend = SmsFactory.getSmsBlend(configId);
        if (smsBlend == null) {
            String msg = "短信通道未初始化: configId=" + configId;
            log.error(msg);
            result.setSuccess(false);
            result.setMessage(msg);
            return result;
        }

        List<String> failReasons = new ArrayList<>();

        for (String target : targets) {
            try {
                NotifyTarget notifyTarget = new NotifyTarget();
                notifyTarget.setPhone(target);
                notifyTarget.setWarnType(params.getWarnType());
                notifyTarget.setNotifyMethod(NotifyMethodEnum.SMS.getCode());

                boolean canSend = ssNotifySendLogService.canSend(notifyTarget);
                if (!canSend) {
                    log.info("手机号 {} 因频率限制未发送 warnLogId={}", target, params.getWarnLogId());
                    continue;
                }

                SmsResponse response = smsBlend.sendMessage(target, templateId, paramMap);
                String responseText = safeResponseText(response);

                if (response != null && response.isSuccess()) {
                    persistSendLog(params, templateId, paramMap, target, responseText, true);
                    result.getSuccessTargets().add(target);
                    log.info("短信发送成功 phone={}, warnLogId={}, templateId={}",
                            target, params.getWarnLogId(), templateId);
                } else {
                    String reason = "阿里云返回失败: " + responseText;
                    log.error("短信发送失败 phone={}, warnLogId={}, templateId={}, response={}",
                            target, params.getWarnLogId(), templateId, responseText);
                    persistSendLog(params, templateId, paramMap, target, responseText, false);
                    result.getFailedTargets().add(target);
                    failReasons.add(target + " => " + reason);
                }
            } catch (Exception e) {
                String reason = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
                log.error("短信发送异常 phone={}, warnLogId={}, templateId={}, error={}",
                        target, params.getWarnLogId(), templateId, reason, e);
                persistSendLog(params, templateId, paramMap, target, reason, false);
                result.getFailedTargets().add(target);
                failReasons.add(target + " => " + reason);
            }
        }

        // 汇总结果（带上首个失败原因，便于中间件日志直接看到）
        if (result.getFailedTargets().isEmpty()) {
            if (result.getSuccessTargets().isEmpty()) {
                result.setSuccess(false);
                result.setMessage("短信未实际发送（可能全部被频率限制跳过）");
            } else {
                result.setSuccess(true);
                result.setMessage("短信全部发送成功");
            }
        } else if (result.getSuccessTargets().isEmpty()) {
            result.setSuccess(false);
            result.setMessage("短信全部发送失败；" + summarizeReasons(failReasons));
        } else {
            result.setSuccess(false);
            result.setMessage("短信部分成功，失败：" + summarizeReasons(failReasons));
        }

        return result;
    }

    private LinkedHashMap<String, String> buildParamMap(NotifyRuleRequest params) {
        LinkedHashMap<String, String> paramMap = new LinkedHashMap<>();
        paramMap.put("warnType", WarnTypeEnum.getDesc(params.getWarnType()));
        paramMap.put("stcd", params.getStcd());
        paramMap.put("stnm", params.getStnm());
        paramMap.put("tm", params.getTm());
        if (params.requiresMeasuredAndThreshold()) {
            Double trigger = params.resolveMeasuredValue();
            Double realtime = params.getRtValue();
            String value = formatNumber(trigger);
            String realtimeStr = formatNumber(realtime);
            String threshold = formatNumber(params.getThresholdValue());
            // value / triggerValue：触发比较值（超限水位、流量变幅等）
            paramMap.put("value", value);
            paramMap.put("triggerValue", value);
            // rtData / rtValue：同一实时监测值（阿里云有的模板用 rtData，有的用 rtValue）
            paramMap.put("rtValue", realtimeStr);
            paramMap.put("rtData", realtimeStr);
            paramMap.put("threshold", threshold);
            paramMap.put("thresholdValue", threshold);
        }
        return paramMap;
    }

    private void persistSendLog(NotifyRuleRequest params,
                                String templateId,
                                LinkedHashMap<String, String> paramMap,
                                String target,
                                String responseText,
                                boolean success) {
        try {
            SsNotifySendLog sendLog = new SsNotifySendLog();
            sendLog.setNotifyMethod(NotifyMethodEnum.SMS.getCode());
            sendLog.setCreateTime(LocalDateTime.now());
            sendLog.setSendTime(LocalDateTime.now());
            sendLog.setBusinessKey(params.getWarnType());
            sendLog.setBusinessId(params.getWarnLogId());
            sendLog.setTargetType(params.getTargetType());
            sendLog.setParams(truncate(JsonUtils.objToJson(paramMap), RESPONSE_MAX_LEN));
            sendLog.setTarget(target);
            sendLog.setTemplateKey(templateId);
            sendLog.setPlatform(PlatformEnum.ALIYUN_SMS.getCode());
            sendLog.setResponse(truncate(responseText, RESPONSE_MAX_LEN));
            sendLog.setSendStatus(success ? StatusEnum.SUCCESS.getCode() : StatusEnum.FAILURE.getCode());
            ssNotifySendLogService.save(sendLog);
        } catch (Exception saveEx) {
            // 落库失败不能吞掉发送结果，必须打出来
            log.error("保存短信发送记录失败 phone={}, warnLogId={}, success={}, response={}, error={}",
                    target, params.getWarnLogId(), success, responseText, saveEx.getMessage(), saveEx);
        }
    }

    private static String safeResponseText(SmsResponse response) {
        if (response == null) {
            return "SmsResponse=null";
        }
        try {
            Object data = response.getData();
            if (data == null) {
                return "success=" + response.isSuccess() + ", data=null";
            }
            String json = JsonUtils.objToJson(data);
            return json != null ? json : String.valueOf(data);
        } catch (Exception e) {
            return "success=" + response.isSuccess() + ", dataToJsonError=" + e.getMessage();
        }
    }

    private static String summarizeReasons(List<String> failReasons) {
        if (failReasons == null || failReasons.isEmpty()) {
            return "";
        }
        // 中间件日志里带首条即可，避免刷屏
        return failReasons.get(0) + (failReasons.size() > 1 ? "（共" + failReasons.size() + "个失败）" : "");
    }

    private static String truncate(String text, int maxLen) {
        if (text == null) {
            return null;
        }
        if (text.length() <= maxLen) {
            return text;
        }
        return text.substring(0, maxLen);
    }

    /** 数值转短信模板字符串；调用前已保证非 null */
    private static String formatNumber(Number num) {
        if (num instanceof Double) {
            double d = (Double) num;
            if (Double.isNaN(d) || Double.isInfinite(d)) {
                throw new IllegalArgumentException("短信模板数值非法：" + d);
            }
            if (d == Math.rint(d) && Math.abs(d) < 1e12) {
                return String.valueOf((long) d);
            }
            return String.valueOf(d);
        }
        return String.valueOf(num);
    }

}
