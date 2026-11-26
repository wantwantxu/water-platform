package com.bixww.notify.weixin.service.impl;

import com.bixww.notify.api.v1.config.NotifyMethodEnum;
import com.bixww.notify.api.v1.dto.NotifyResult;
import com.bixww.notify.api.v1.dto.NotifyRuleRequest;
import com.bixww.notify.api.v1.dto.NotifyTplParams;
import com.bixww.notify.sendLog.dto.NotifyTarget;
import com.bixww.notify.sendLog.model.SsNotifySendLog;
import com.bixww.notify.sendLog.service.SsNotifySendLogService;
import com.bixww.notify.weixin.config.WxMpProperties;
import com.bixww.notify.weixin.service.WeixinService;
import com.bixww.xcommon.constants.StatusEnum;
import com.bixww.xcommon.util.DateUtils;
import com.bixww.xcommon.util.JsonUtils;
import com.bixww.xcommon.util.StringUtils;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.template.WxMpTemplateData;
import me.chanjar.weixin.mp.bean.template.WxMpTemplateMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;


@Service
public class WeixinServiceImpl implements WeixinService {
    private final Logger log = LoggerFactory.getLogger(WeixinServiceImpl.class);

    @Autowired
    private SsNotifySendLogService ssNotifySendLogService;
    @Autowired
    private WxMpService wxMpService;
    @Autowired
    private WxMpProperties properties;

    @Override
    public NotifyResult send(String templateId, List<String> targetList, NotifyRuleRequest notifyRuleRequest) {
            NotifyResult result = new NotifyResult();
            result.setTimestamp(System.currentTimeMillis());
            result.setTaskId(UUID.randomUUID().toString());

            // 模板ID：优先用按报警类型映射的 templateId，为空时回退全局 wx.mp.templateId 配置
            String tplId = StringUtils.isNotBlank(templateId) ? templateId : properties.getTemplateId();

            for (String wxUser : targetList) {
                try {
                    WxMpTemplateMessage templateMessage = WxMpTemplateMessage.builder()
                            .toUser(wxUser)
                            .templateId(tplId)
                            .build();
                    templateMessage.addData(new WxMpTemplateData("first", notifyRuleRequest.getWarnType(), "#EE2C2C"));
                    templateMessage.addData(new WxMpTemplateData("keyword1", DateUtils.now()));
                    templateMessage.addData(new WxMpTemplateData("keyword2", notifyRuleRequest.getStnm() + "(" + notifyRuleRequest.getStcd() + ")"));
                    templateMessage.addData(new WxMpTemplateData("keyword3", buildContent(notifyRuleRequest)));
                    templateMessage.addData(new WxMpTemplateData("remark", notifyRuleRequest.getWarnType()));

                    // 判断是否允许发送
                    NotifyTarget notifyTarget = new NotifyTarget();
                    notifyTarget.setPhone(wxUser);
                    notifyTarget.setWarnType(notifyRuleRequest.getWarnType());
                    notifyTarget.setNotifyMethod(NotifyMethodEnum.WECHAT.getCode());

                    boolean canSend = ssNotifySendLogService.canSend(notifyTarget);
                    if (canSend) {
                        String response = wxMpService.getTemplateMsgService().sendTemplateMsg(templateMessage);

                        // 保存日志
                        SsNotifySendLog ssNotifySendLog = new SsNotifySendLog();
                        ssNotifySendLog.setNotifyMethod(NotifyMethodEnum.WECHAT.getCode());
                        ssNotifySendLog.setCreateTime(LocalDateTime.now());
                        ssNotifySendLog.setSendTime(LocalDateTime.now());
                        ssNotifySendLog.setTarget(wxUser);
                        ssNotifySendLog.setTargetType(notifyRuleRequest.getTargetType());
                        ssNotifySendLog.setTemplateKey(tplId);
                        ssNotifySendLog.setResponse(JsonUtils.objToJson(response));
                        ssNotifySendLog.setBusinessKey(notifyRuleRequest.getWarnType());
                        ssNotifySendLog.setBusinessId(notifyRuleRequest.getWarnLogId());
                        ssNotifySendLog.setSendStatus(StatusEnum.SUCCESS.getCode());
                        ssNotifySendLogService.save(ssNotifySendLog);

                        result.getSuccessTargets().add(wxUser);
                    } else {
                        log.info("用户 {} 因频率限制未发送", wxUser);
                    }
                } catch (Exception e) {
                    log.error("微信通知发送失败，用户={}，错误={}", wxUser, e.getMessage(), e);
                    result.getFailedTargets().add(wxUser);
                }
            }

            if (result.getFailedTargets().isEmpty()) {
                result.setSuccess(true);
                result.setMessage("全部发送成功");
            } else if (result.getSuccessTargets().isEmpty()) {
                result.setSuccess(false);
                result.setMessage("全部发送失败");
            } else {
                result.setSuccess(false);
                result.setMessage("部分成功，失败用户：" + result.getFailedTargets());
            }
            return result;
    }


    public String buildContent(NotifyTplParams params) {
        params.requireAlarmFields();
        if (!params.requiresMeasuredAndThreshold()) {
            return params.getStnm() + "(" + params.getStcd() + ")，缺报，监测时间：" + params.getTm();
        }
        return "${stnm}(${stcd})，报警值：${value}，阈值：${threshold}，监测时间：${tm}"
                .replace("${stnm}", params.getStnm())
                .replace("${stcd}", params.getStcd())
                .replace("${threshold}", String.valueOf(params.getThresholdValue()))
                .replace("${value}", String.valueOf(params.resolveMeasuredValue()))
                .replace("${tm}", params.getTm());
    }
}
