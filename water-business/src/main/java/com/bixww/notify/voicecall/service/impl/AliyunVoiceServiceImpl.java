package com.bixww.notify.voicecall.service.impl;

import com.aliyun.dyvmsapi20170525.models.*;
import com.bixww.notify.api.v1.config.NotifyMethodEnum;
import com.bixww.notify.api.v1.config.PlatformEnum;
import com.bixww.notify.api.v1.dto.NotifyResult;
import com.bixww.notify.api.v1.dto.NotifyRuleRequest;
import com.bixww.notify.sendLog.dto.NotifyTarget;
import com.bixww.notify.sendLog.model.SsNotifySendLog;
import com.bixww.notify.sendLog.service.SsNotifySendLogService;
import com.bixww.notify.voicecall.service.AliyunVoiceService;
import com.bixww.xcommon.constants.StatusEnum;
import com.bixww.xcommon.constants.WarnTypeEnum;
import com.bixww.xcommon.util.CollectionUtils;
import com.bixww.xcommon.util.JsonUtils;
import com.bixww.xcommon.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class AliyunVoiceServiceImpl implements AliyunVoiceService {
    private static final Logger log = LoggerFactory.getLogger(AliyunVoiceServiceImpl.class);

    @Autowired
    private SsNotifySendLogService ssNotifySendLogService;
    @Autowired
    private com.aliyun.dyvmsapi20170525.Client vmsClient;

    public String send(String ttsCode, String calledNumber, NotifyRuleRequest notifyRuleRequest) throws Exception {
        NotifyTarget notifyTarget = new NotifyTarget();
        notifyTarget.setPhone(calledNumber);
        notifyTarget.setWarnType(notifyRuleRequest.getWarnType());
        notifyTarget.setNotifyMethod(NotifyMethodEnum.VOICE_CALL.getCode());
        boolean manual = Boolean.TRUE.equals(notifyRuleRequest.getManual());
        if (!manual && !ssNotifySendLogService.canSend(notifyTarget)) {
            log.warn("[语音呼叫] 跳过：30分钟内已拨打过，number={}, warnType={}", calledNumber, notifyRuleRequest.getWarnType());
            return null;
        }

        log.info("[语音呼叫] 发起拨打 warnLogId={}, number={}, ttsCode={}, manual={}",
                notifyRuleRequest.getWarnLogId(), calledNumber, ttsCode, manual);
        notifyRuleRequest.requireAlarmFields();
        String outId = UUID.randomUUID().toString();
        Map<String, String> params = buildTtsParams(notifyRuleRequest);
        log.info("[语音呼叫] ttsParam warnLogId={}, ttsCode={}, params={}",
                notifyRuleRequest.getWarnLogId(), ttsCode, params);
        SingleCallByTtsRequest request = new SingleCallByTtsRequest()
                .setCalledShowNumber("02131444314")
                .setCalledNumber(calledNumber)
                .setTtsCode(ttsCode)
                .setTtsParam(JsonUtils.objToJson(params))
                .setPlayTimes(2)
                .setOutId(outId);
        SingleCallByTtsResponse response = vmsClient.singleCallByTts(request);
        String code = response.getBody().getCode();
        String message = response.getBody().getMessage();
        params.put("outId", outId);
        SsNotifySendLog ssNotifySendLog = new SsNotifySendLog();
        ssNotifySendLog.setNotifyMethod(NotifyMethodEnum.VOICE_CALL.getCode());
        ssNotifySendLog.setCreateTime(LocalDateTime.now());
        ssNotifySendLog.setSendTime(LocalDateTime.now());
        ssNotifySendLog.setParams(JsonUtils.objToJson(params));
        ssNotifySendLog.setTarget(calledNumber);
        ssNotifySendLog.setTargetType(notifyRuleRequest.getTargetType());
        ssNotifySendLog.setTemplateKey(ttsCode);
        ssNotifySendLog.setPlatform(PlatformEnum.ALIYUN_VOICE.getCode());
        ssNotifySendLog.setResponse(JsonUtils.objToJson(response.getBody()));
        ssNotifySendLog.setBusinessKey(notifyRuleRequest.getWarnType());
        ssNotifySendLog.setBusinessId(notifyRuleRequest.getWarnLogId());
        ssNotifySendLog.setSendStatus("OK".equals(code) ? StatusEnum.SUCCESS.getCode() : StatusEnum.FAILURE.getCode());
        ssNotifySendLog.setOutId(outId);
        ssNotifySendLogService.save(ssNotifySendLog);
        if (!"OK".equals(code)) {
            log.error("[语音呼叫] 阿里云返回失败 number={}, code={}, message={}", calledNumber, code, message);
            return null;
        }
        log.info("[语音呼叫] 阿里云受理成功 number={}, callId={}", calledNumber, response.getBody().getCallId());
        return response.getBody().getCallId();
    }

    @Override
    public NotifyResult send(String ttsCode, List<String> calledNumbers, NotifyRuleRequest notifyRuleRequest) {
        NotifyResult notifyResult = new NotifyResult();
        notifyResult.setTimestamp(System.currentTimeMillis());
        notifyResult.setTaskId(UUID.randomUUID().toString());

        if (CollectionUtils.isEmpty(calledNumbers)) {
            notifyResult.setSuccess(false);
            notifyResult.setMessage("语音呼叫失败：未找到可拨打的手机号");
            return notifyResult;
        }

        for (String number : calledNumbers) {
            try {
                String callId = send(ttsCode, number, notifyRuleRequest);
                if (StringUtils.isNotBlank(callId)) {
                    notifyResult.getSuccessTargets().add(number);
                } else {
                    notifyResult.getFailedTargets().add(number);
                }
            } catch (Exception e) {
                log.error("语音呼叫异常: {}", number, e);
                notifyResult.getFailedTargets().add(number);
            }
        }

        if (!notifyResult.getSuccessTargets().isEmpty() && notifyResult.getFailedTargets().isEmpty()) {
            notifyResult.setSuccess(true);
            notifyResult.setMessage("语音呼叫全部成功");
        } else if (notifyResult.getSuccessTargets().isEmpty()) {
            notifyResult.setSuccess(false);
            boolean manual = Boolean.TRUE.equals(notifyRuleRequest.getManual());
            notifyResult.setMessage(manual
                    ? "语音呼叫全部失败，请检查手机号或阿里云语音配置"
                    : "语音呼叫全部失败，请检查手机号、阿里云语音配置或30分钟内是否已拨打");
        } else {
            notifyResult.setSuccess(false);
            notifyResult.setMessage("语音呼叫部分成功，失败号码：" + notifyResult.getFailedTargets());
        }

        log.info("[语音呼叫] 批量结束 warnLogId={}, success={}, ok={}, fail={}, message={}",
                notifyRuleRequest.getWarnLogId(), notifyResult.isSuccess(),
                notifyResult.getSuccessTargets(), notifyResult.getFailedTargets(), notifyResult.getMessage());
        return notifyResult;
    }

    /**
     * 组装阿里云 TTS 变量。
     * <ul>
     *   <li>rtData：触发/累计/变幅值</li>
     *   <li>rtValue：仅告警显式带了当前监测值时传（有则传，无则不传，不做回退）</li>
     *   <li>hour：雨量 1/3/6h 共用模板时区分累计小时数</li>
     * </ul>
     */
    private Map<String, String> buildTtsParams(NotifyRuleRequest req) {
        Map<String, String> params = new HashMap<>();
        params.put("stnm", req.getStnm());
        if (!req.requiresMeasuredAndThreshold()) {
            return params;
        }
        Double measured = req.resolveMeasuredValue();
        params.put("rtData", String.valueOf(measured.intValue()));
        if (req.getRtValue() != null) {
            params.put("rtValue", String.valueOf(req.getRtValue().intValue()));
        }

        Integer hour = resolveHour(req);
        if (hour != null) {
            params.put("hour", String.valueOf(hour));
        }
        return params;
    }

    /** 优先用告警 duration；否则按雨量 warnType 推断 1/3/6 */
    private static Integer resolveHour(NotifyRuleRequest req) {
        if (req.getDuration() != null && req.getDuration() > 0) {
            return req.getDuration();
        }
        String warnType = req.getWarnType();
        if (WarnTypeEnum.Type.RAIN_OVER_1H.getCode().equals(warnType)) {
            return 1;
        }
        if (WarnTypeEnum.Type.RAIN_OVER_3H.getCode().equals(warnType)) {
            return 3;
        }
        if (WarnTypeEnum.Type.RAIN_OVER_6H.getCode().equals(warnType)) {
            return 6;
        }
        return null;
    }
}
