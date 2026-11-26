package com.bixww.notify.sms4j.controller;

import com.bixww.notify.api.v1.config.NotifyTemplateConfig;
import com.bixww.notify.sms4j.service.SmsService;
import com.bixww.xcommon.vo.CommonResult;
import org.dromara.sms4j.api.SmsBlend;
import org.dromara.sms4j.core.factory.SmsFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;

/**
 * 短信通知接口。
 * <p>sendCode 用于发送手机验证码，直接调用 sms4j，不走规则引擎。</p>
 */
@RestController
@RequestMapping("/ss/notify/sms")
public class SmsNotifyController {

    private static final Logger log = LoggerFactory.getLogger(SmsNotifyController.class);

    @Autowired
    private SmsService smsService;
    @Autowired
    private NotifyTemplateConfig notifyTemplateConfig;

    @Value("${platform.config.id}")
    private String configId;

    /**
     * 发送短信验证码（独立于规则引擎，直接调用 sms4j）。
     *
     * @param phone 手机号
     * @param code  验证码
     * @return 发送结果
     */
    @PostMapping("/sendCode")
    public CommonResult<String> sendCode(@RequestParam String phone, @RequestParam String code) {
        try {
            SmsBlend smsBlend = SmsFactory.getSmsBlend(configId);
            LinkedHashMap<String, String> paramMap = new LinkedHashMap<>();
            paramMap.put("code", code);
            smsBlend.sendMessage(phone, "SMS_VERIFICATION_CODE", paramMap);
            log.info("验证码短信已发送: phone={}, code={}", phone, code);
            return CommonResult.success("验证码已发送");
        } catch (Exception e) {
            log.error("验证码短信发送失败: phone={}, error={}", phone, e.getMessage(), e);
            return CommonResult.failed("短信发送失败: " + e.getMessage());
        }
    }
}
