package com.bixww.notify.sms4j.service.impl;

import com.bixww.notify.api.v1.dto.NotifyResult;
import com.bixww.notify.api.v1.dto.NotifyTplParams;
import com.bixww.notify.sms4j.service.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/**
 * 邮件通知发送。
 * <p>
 * targetList 为渠道账号配置（ss_config_channel_account）中启用的邮箱地址列表。
 * 使用 spring-boot-starter-mail 的 JavaMailSender 逐个发送。
 * </p>
 * <p>
 * 注意：需要在 application.yml / notify-configs.yml 配置 spring.mail.host/port/username/password。
 * 未配置时 JavaMailSender 注入失败，发送记录为失败但不影响其他渠道。
 * </p>
 */
@Service
public class EmailServiceImpl implements EmailService {
    private static final Logger log = LoggerFactory.getLogger(EmailServiceImpl.class);

    /** 邮件发件人（配置 spring.mail.username 时自动取用） */
    @Value("${spring.mail.username:}")
    private String from;

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Override
    public NotifyResult send(String templateId, List<String> targetList, NotifyTplParams params) {
        NotifyResult result = new NotifyResult();
        result.setTimestamp(System.currentTimeMillis());
        result.setTaskId(UUID.randomUUID().toString());

        if (mailSender == null) {
            log.error("邮件发送失败：未配置 spring.mail.* SMTP 参数，JavaMailSender 不可用");
            result.setSuccess(false);
            result.setMessage("邮件服务未配置（缺少 spring.mail.* 配置）");
            result.getFailedTargets().addAll(targetList);
            return result;
        }

        String content = buildContent(templateId, params);
        if (content == null) {
            result.setSuccess(false);
            result.setMessage("邮件通知文案渲染失败");
            return result;
        }

        String subject = "报警通知：" + params.getWarnType();

        for (String to : targetList) {
            try {
                SimpleMailMessage message = new SimpleMailMessage();
                message.setFrom(from);
                message.setTo(to);
                message.setSubject(subject);
                message.setText(content);
                mailSender.send(message);
                result.getSuccessTargets().add(to);
                log.info("邮件发送成功: {}", to);
            } catch (Exception e) {
                log.error("邮件发送异常: to={}, err={}", to, e.getMessage(), e);
                result.getFailedTargets().add(to);
            }
        }

        if (result.getFailedTargets().isEmpty()) {
            result.setSuccess(true);
            result.setMessage("邮件全部发送成功");
        } else if (result.getSuccessTargets().isEmpty()) {
            result.setSuccess(false);
            result.setMessage("邮件全部发送失败");
        } else {
            result.setSuccess(false);
            result.setMessage("邮件部分发送成功，失败：" + result.getFailedTargets());
        }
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
}
