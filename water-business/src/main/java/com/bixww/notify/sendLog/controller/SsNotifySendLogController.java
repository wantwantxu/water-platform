package com.bixww.notify.sendLog.controller;

import com.bixww.notify.sendLog.model.SsNotifySendLog;
import com.bixww.notify.sendLog.service.SsNotifySendLogService;
import com.bixww.notify.sendLog.vo.NotifySendLogQuery;
import com.bixww.xcommon.vo.CommonResult;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


@Slf4j
@RestController
@RequestMapping(value = "/ss/notify/sendLog")
public class SsNotifySendLogController {

    @Autowired
    private SsNotifySendLogService service;


    @PostMapping(value = "/listPage")
    @ResponseBody
    public CommonResult<IPage<SsNotifySendLog>> listPage(@RequestBody NotifySendLogQuery query) {
        return CommonResult.success(service.listPage(query));
    }

    @PostMapping(value = "/cancelPending")
    @ResponseBody
    public CommonResult<Integer> cancelPending(@RequestParam("id") Integer id) {
        return CommonResult.success(service.cancelPending(id));
    }
}
