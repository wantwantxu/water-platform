package com.bixww.duty.controller;


import com.bixww.duty.service.SsTelemetryMessageService;
import com.bixww.xcommon.vo.CommonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/ss/duty/telemetryMessage")
public class SsTelemetryMessageController {

    @Autowired
    private SsTelemetryMessageService service;


    @GetMapping("/getLatestMessage")
    public CommonResult<String> getLatestMessage(String stcd) {
        return CommonResult.success(service.getLatestMessage(stcd));
    }

}
