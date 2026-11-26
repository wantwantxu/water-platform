package com.bixww.notify.sms4j.controller;

import com.bixww.notify.api.v1.dto.NotifyResult;
import com.bixww.notify.sendLog.vo.NotifySendLogQuery;
import com.bixww.notify.sms4j.service.WechatWorkService;
import com.bixww.xcommon.vo.CommonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/ss/notify/wechatWork")
public class WechatWorkNotifyController {
    @Autowired
    private WechatWorkService wechatWorkService;


    @RequestMapping(value = "/send")
    @ResponseBody
    public CommonResult<NotifyResult> listPage(NotifySendLogQuery query) {
        return CommonResult.success(wechatWorkService.send(null, null, null));
    }

}
