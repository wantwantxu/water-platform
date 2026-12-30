package com.bixww.auth.sys.controller;

import com.bixww.auth.sys.model.SsSysOperationLog;
import com.bixww.auth.sys.query.SsSysOperationLogQuery;
import com.bixww.auth.sys.service.SsSysOperationLogService;
import com.bixww.common.vo.CommonResult;
import com.bixww.xcommon.vo.IPage;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 操作日志（ss_sys_operation_log）查询接口
 */
@RestController
@Api(tags = "sysOperationLog", description = "操作日志")
@RequestMapping(value = "/sysOperationLog")
public class SsSysOperationLogController {

    @Autowired
    private SsSysOperationLogService operationLogService;

    @ApiOperation("操作日志分页查询")
    @GetMapping(value = "/list")
    public CommonResult<IPage<SsSysOperationLog>> list(SsSysOperationLogQuery query) {
        return CommonResult.success(operationLogService.listPage(query));
    }
}
