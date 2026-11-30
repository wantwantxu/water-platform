package com.bixww.ss.controller;

import com.bixww.ss.model.SysPortalConfig;
import com.bixww.ss.query.SysPortalConfigQuery;
import com.bixww.ss.service.SysPortalConfigService;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 门户参数配置接口。
 * <p>
 * 通用系统级参数存储，供各前端门户应用（如 hydrolink-ui）读取雨量阈值、地图参数等配置。
 * 管理端在 datahub-ui 的「门户参数配置」界面维护；门户端通过 getBySystem 一次性拉取。
 * </p>
 */
@Api("门户参数配置")
@RestController
@RequestMapping("/ss/portalConfig")
public class SysPortalConfigController {

    @Resource
    private SysPortalConfigService service;

    @ApiOperation("查询门户参数配置列表")
    @GetMapping("/list")
    public CommonResult<List<SysPortalConfig>> list(SysPortalConfigQuery query) {
        List<SysPortalConfig> list = service.list(query);
        return CommonResult.success(list);
    }

    @ApiOperation("按系统编码取全部参数（key→value 映射，供门户应用读取）")
    @GetMapping("/getBySystem")
    public CommonResult<Map<String, String>> getBySystem(@RequestParam("systemCode") String systemCode) {
        Map<String, String> result = service.getBySystem(systemCode);
        return CommonResult.success(result);
    }

    @ApiOperation("新增门户参数配置")
    @PostMapping("/save")
    public CommonResult<Integer> save(@RequestBody SysPortalConfigQuery query) {
        return CommonResult.success(service.save(query));
    }

    @ApiOperation("修改门户参数配置")
    @PostMapping("/update")
    public CommonResult<Integer> update(@RequestBody SysPortalConfigQuery query) {
        return CommonResult.success(service.update(query));
    }

    @ApiOperation("删除门户参数配置")
    @PostMapping("/delete")
    public CommonResult<Integer> delete(@RequestBody SysPortalConfigQuery query) {
        BigDecimal id = query.getId();
        return CommonResult.success(service.delete(id));
    }

    @ApiOperation("批量删除门户参数配置")
    @PostMapping("/deleteMultiple")
    public CommonResult<Integer> deleteMultiple(@RequestBody BigDecimal[] ids) {
        return CommonResult.success(service.deleteMultiple(ids));
    }
}
