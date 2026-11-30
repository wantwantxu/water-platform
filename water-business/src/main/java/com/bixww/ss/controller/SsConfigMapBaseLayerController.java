package com.bixww.ss.controller;

import com.bixww.ss.model.SsConfigMapBaseLayer;
import com.bixww.ss.query.SsConfigMapBaseLayerQuery;
import com.bixww.ss.service.SsConfigMapBaseLayerService;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;

@Api("底图配置")
@RestController
@RequestMapping("/ss/config/mapBaseLayer")
public class SsConfigMapBaseLayerController {

    @Resource
    private SsConfigMapBaseLayerService service;

    @ApiOperation("查询底图配置")
    @GetMapping("/list")
    public CommonResult<List<SsConfigMapBaseLayer>> list(SsConfigMapBaseLayerQuery query) {
        return CommonResult.success(service.list(query));
    }

    @ApiOperation("根据系统ID查询底图配置")
    @GetMapping("/listBySysId")
    public CommonResult<List<SsConfigMapBaseLayer>> listBySysId(@RequestParam("sysId") String sysId) {
        SsConfigMapBaseLayerQuery query = new SsConfigMapBaseLayerQuery();
        query.setSysId(sysId);
        return CommonResult.success(service.list(query));
    }

    @ApiOperation("新增底图配置")
    @PostMapping("/save")
    public CommonResult<Integer> save(@RequestBody SsConfigMapBaseLayerQuery query) {
        return CommonResult.success(service.save(query));
    }

    @ApiOperation("修改底图配置")
    @PostMapping("/update")
    public CommonResult<Integer> update(@RequestBody SsConfigMapBaseLayerQuery query) {
        return CommonResult.success(service.update(query));
    }

    @ApiOperation("删除底图配置")
    @PostMapping("/delete")
    public CommonResult<Integer> delete(@RequestBody SsConfigMapBaseLayerQuery query) {
        BigDecimal id = query.getId();
        return CommonResult.success(service.delete(id));
    }

    @ApiOperation("批量删除底图配置")
    @PostMapping("/deleteMultiple")
    public CommonResult<Integer> deleteMultiple(@RequestBody BigDecimal[] ids) {
        return CommonResult.success(service.deleteMultiple(ids));
    }
}
