package com.bixww.notify.notifyRule.controller;

import com.bixww.notify.api.v1.config.NotifyMethodEnum;
import com.bixww.notify.api.v1.dto.NotifyResult;
import com.bixww.notify.api.v1.dto.NotifyRuleRequest;
import com.bixww.notify.notifyRule.model.SsConfigChannelAccount;
import com.bixww.notify.notifyRule.service.SsConfigChannelAccountService;
import com.bixww.notify.sms4j.service.DingdingService;
import com.bixww.notify.sms4j.service.EmailService;
import com.bixww.notify.sms4j.service.WechatWorkService;
import com.bixww.xcommon.util.StringUtils;
import com.bixww.xcommon.vo.CommonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

/**
 * 渠道账号配置（钉钉群webhook / 企业微信群webhook / 邮箱）。
 */
@RestController
@RequestMapping(value = "/ss/notify/channelAccount")
public class SsConfigChannelAccountController {

    @Autowired
    private SsConfigChannelAccountService service;
    @Autowired
    private DingdingService dingdingService;
    @Autowired
    private WechatWorkService wechatWorkService;
    @Autowired
    private EmailService emailService;

    @GetMapping("/list")
    public CommonResult<List<SsConfigChannelAccount>> list() {
        List<SsConfigChannelAccount> list = service.list();
        return CommonResult.success(list);
    }

    /**
     * 测试发送：向指定渠道账号发送一条测试文字，验证 webhook / 邮箱配置是否生效。
     *
     * @param id 渠道账号 id
     */
    @PostMapping("/test")
    public CommonResult<String> test(@RequestParam(name = "id") Integer id) {
        SsConfigChannelAccount account = service.list().stream()
                .filter(a -> a.getId() != null && a.getId().equals(id))
                .findFirst()
                .orElse(null);
        if (account == null) {
            return CommonResult.failed("账号不存在");
        }
        if (!StringUtils.isNotBlank(account.getTargetAddress())) {
            return CommonResult.failed("目标地址为空，无法测试");
        }
        try {
            NotifyResult result = dispatchTest(account);
            if (result != null && result.isSuccess()) {
                return CommonResult.success(result.getMessage());
            }
            return CommonResult.failed(result == null ? "测试发送失败" : result.getMessage());
        } catch (Exception e) {
            return CommonResult.failed("测试发送异常：" + e.getMessage());
        }
    }

    /**
     * 根据渠道类型把测试文案分发到对应发送服务（仅向该账号单发一条测试消息）。
     */
    private NotifyResult dispatchTest(SsConfigChannelAccount account) {
        String testContent = buildTestContent(account);
        List<String> targets = Collections.singletonList(account.getTargetAddress());

        String channelType = account.getChannelType();
        if (NotifyMethodEnum.DINGDING.getCode().equalsIgnoreCase(channelType)) {
            NotifyRuleRequest params = buildTestParams();
            return dingdingService.send(testContent, targets, params);
        }
        if (NotifyMethodEnum.WECHAT_WORK.getCode().equalsIgnoreCase(channelType)) {
            NotifyRuleRequest params = buildTestParams();
            return wechatWorkService.send(testContent, targets, params);
        }
        if (NotifyMethodEnum.EMAIL.getCode().equalsIgnoreCase(channelType)) {
            NotifyRuleRequest params = buildTestParams();
            return emailService.send(testContent, targets, params);
        }
        NotifyResult unsupported = new NotifyResult();
        unsupported.setSuccess(false);
        unsupported.setMessage("暂不支持的渠道类型：" + channelType);
        return unsupported;
    }

    private String buildTestContent(SsConfigChannelAccount account) {
        String typeDesc;
        String channelType = account.getChannelType();
        if (NotifyMethodEnum.DINGDING.getCode().equalsIgnoreCase(channelType)) {
            typeDesc = "钉钉";
        } else if (NotifyMethodEnum.WECHAT_WORK.getCode().equalsIgnoreCase(channelType)) {
            typeDesc = "企业微信";
        } else if (NotifyMethodEnum.EMAIL.getCode().equalsIgnoreCase(channelType)) {
            typeDesc = "邮箱";
        } else {
            typeDesc = channelType;
        }
        String content = "【测试通知】这是一条来自值班系统的测试消息（" + typeDesc + "渠道：" + account.getName()
                + "）。收到即表示该渠道账号配置正常。";
        // 钉钉关键词校验：测试消息同样需要带上配置的关键词
        if (NotifyMethodEnum.DINGDING.getCode().equalsIgnoreCase(channelType)
                && StringUtils.isNotBlank(account.getKeyword())) {
            String kw = account.getKeyword().trim().split("[,，]")[0].trim();
            if (StringUtils.isNotBlank(kw) && !content.contains(kw)) {
                content = kw + " " + content;
            }
        }
        return content;
    }

    private NotifyRuleRequest buildTestParams() {
        NotifyRuleRequest params = new NotifyRuleRequest();
        params.setStnm("测试账号");
        params.setStcd("TEST");
        params.setWarnType("periodic_missing");
        params.setTm(java.time.LocalDateTime.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        return params;
    }

    @PostMapping("/save")
    public CommonResult<Integer> save(@RequestBody SsConfigChannelAccount account) {
        try {
            return CommonResult.success(service.save(account));
        } catch (Exception e) {
            return CommonResult.failed();
        }
    }

    @PostMapping("/update")
    public CommonResult<Integer> update(@RequestBody SsConfigChannelAccount account) {
        try {
            return CommonResult.success(service.update(account));
        } catch (Exception e) {
            return CommonResult.failed();
        }
    }

    @GetMapping("/delete")
    public CommonResult<Integer> delete(@RequestParam(name = "id") Integer id) {
        try {
            return CommonResult.success(service.delete(id));
        } catch (Exception e) {
            return CommonResult.failed();
        }
    }

    @PostMapping("/updateStatus")
    public CommonResult<Integer> updateStatus(@RequestParam(name = "id") Integer id,
                                     @RequestParam(name = "status") Integer status) {
        try {
            return CommonResult.success(service.updateStatus(id, status));
        } catch (Exception e) {
            return CommonResult.failed();
        }
    }
}
