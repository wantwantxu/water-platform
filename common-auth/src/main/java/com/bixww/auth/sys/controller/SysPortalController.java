package com.bixww.auth.sys.controller;

import com.bixww.auth.sys.service.SysPortalService;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 门户初始化聚合接口。
 */
@RestController
@RequestMapping("/sysPortal")
@Api(tags = "门户初始化")
@RequiredArgsConstructor
public class SysPortalController {

    private final SysPortalService sysPortalService;

    @ApiOperation("门户初始化（聚合用户/菜单/图层/系统数据）")
    @GetMapping("/init")
    public CommonResult<Map<String, Object>> init(
            @RequestParam(value = "systemCode", required = false) String systemCode) {
        return CommonResult.success(sysPortalService.init(systemCode));
    }
}
