package com.bixww.duty.controller;

import com.bixww.duty.model.SsExternalTransferLog;
import com.bixww.duty.query.ExternalTransferConfigQuery;
import com.bixww.duty.service.SsExternalTransferLogService;
import com.bixww.xcommon.vo.CommonResult;
import com.bixww.xcommon.vo.IPage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/ss/duty/externalTransferLog")
public class SsExternalTransferLogController {
    @Autowired
    private SsExternalTransferLogService service;

    @GetMapping("/list")
    public CommonResult<IPage<SsExternalTransferLog>> list(ExternalTransferConfigQuery query) {
        return CommonResult.success(service.list(query));
    }
}
