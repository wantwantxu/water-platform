package com.bixww.ss.controller;

import com.bixww.ss.model.SsConfigMapLayer;
import com.bixww.ss.query.SsConfigMapLayerQuery;
import com.bixww.ss.service.SsConfigMapLayerService;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;

@Api("图层配置")
@RestController
@RequestMapping("/ss/config/mapLayer")
public class SsConfigMapLayerController {

    @Resource
    private SsConfigMapLayerService service;

    @ApiOperation("查询图层配置")
    @GetMapping("/list")
    public CommonResult<List<SsConfigMapLayer>> list(SsConfigMapLayerQuery query) {
        return CommonResult.success(service.list(query));
    }

    @ApiOperation("根据系统ID查询图层配置")
    @GetMapping("/listBySysId")
    public CommonResult<List<SsConfigMapLayer>> listBySysId(@RequestParam("sysId") String sysId) {
        SsConfigMapLayerQuery query = new SsConfigMapLayerQuery();
        query.setSysId(sysId);
        return CommonResult.success(service.list(query));
    }

    @ApiOperation("新增图层配置")
    @PostMapping("/save")
    public CommonResult<Integer> save(@RequestBody SsConfigMapLayerQuery query) {
        return CommonResult.success(service.save(query));
    }

    @ApiOperation("修改图层配置")
    @PostMapping("/update")
    public CommonResult<Integer> update(@RequestBody SsConfigMapLayerQuery query) {
        return CommonResult.success(service.update(query));
    }

    @ApiOperation("删除图层配置")
    @PostMapping("/delete")
    public CommonResult<Integer> delete(@RequestBody SsConfigMapLayerQuery query) {
        BigDecimal id = query.getId();
        return CommonResult.success(service.delete(id));
    }

    @ApiOperation("批量删除图层配置")
    @PostMapping("/deleteMultiple")
    public CommonResult<Integer> deleteMultiple(@RequestBody BigDecimal[] ids) {
        return CommonResult.success(service.deleteMultiple(ids));
    }
}
