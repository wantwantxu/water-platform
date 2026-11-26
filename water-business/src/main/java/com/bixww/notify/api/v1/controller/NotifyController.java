package com.bixww.notify.api.v1.controller;

import com.bixww.notify.api.v1.dto.NotifyResult;
import com.bixww.notify.api.v1.dto.NotifyRuleRequest;
import com.bixww.notify.api.v1.service.NotifyEscalationService;
import com.bixww.notify.api.v1.service.NotifyMiddlewareService;
import com.bixww.xcommon.vo.CommonResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 通知服务 HTTP 接口。
 * <p>
 * 提供按规则发送通知及升级任务取消能力，供独立部署或跨服务调用。
 * </p>
 */
@RestController
@RequestMapping("/ss/notify/v1")
public class NotifyController {
    private static final Logger log = LoggerFactory.getLogger(NotifyController.class);

    @Autowired
    private NotifyMiddlewareService notifyMiddlewareService;
    @Autowired
    private NotifyEscalationService notifyEscalationService;

    /**
     * 按通知规则发送通知。
     *
     * @param notifyRuleRequest 通知规则请求
     * @return 发送结果
     */
    @PostMapping("/sendByRule")
    public CommonResult<NotifyResult> sendByRule(@RequestBody NotifyRuleRequest notifyRuleRequest) {
        log.debug("收到参数：" + notifyRuleRequest);
        try {
            NotifyResult result = notifyMiddlewareService.sendNotifyByRule(notifyRuleRequest);
            return result.isSuccess() ? CommonResult.success(result) : CommonResult.failed(result.getMessage());
        } catch (Exception ex) {
            log.error(ex.getMessage(), ex);
            return CommonResult.failed(ex.getMessage());
        }
    }

    /**
     * 取消单条待升级通知。
     *
     * @param id 待通知记录 ID
     * @return 取消条数
     */
    @GetMapping("/escalation/cancelPending")
    public CommonResult<Integer> cancelPending(@RequestParam("id") Integer id) {
        return CommonResult.success(notifyEscalationService.cancelPending(id));
    }

    /**
     * 取消指定告警下的所有待升级通知。
     *
     * @param warnLogId 告警日志 ID
     * @return 取消条数
     */
    @GetMapping("/escalation/cancelByWarnLog")
    public CommonResult<Integer> cancelByWarnLog(@RequestParam("warnLogId") Integer warnLogId) {
        return CommonResult.success(notifyEscalationService.cancelPendingByWarnLogId(warnLogId));
    }
}
