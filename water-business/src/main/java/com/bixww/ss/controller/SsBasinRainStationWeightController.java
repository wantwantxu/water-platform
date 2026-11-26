package com.bixww.ss.controller;

import com.bixww.ss.model.SsBasinRainStationWeight;
import com.bixww.ss.query.SsBasinRainStationWeightQuery;
import com.bixww.ss.service.SsBasinRainStationWeightService;
import com.bixww.xcommon.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@Api(tags = "流域实测雨量站权重管理")
@RestController
@RequestMapping("/ss/basinRainStationWeight")
public class SsBasinRainStationWeightController {

    @Resource
    private SsBasinRainStationWeightService service;

    @ApiOperation("新增流域权重")
    @PostMapping("/insert")
    public CommonResult<Integer> insert(@RequestBody SsBasinRainStationWeightQuery query) {
        return CommonResult.success(service.insert(query));
    }

    @ApiOperation("删除流域权重")
    @PostMapping("/delete")
    public CommonResult<Integer> delete(@RequestBody SsBasinRainStationWeightQuery query) {
        return CommonResult.success(service.delete(query.getId()));
    }

    @ApiOperation("批量删除流域权重")
    @PostMapping("/deleteMultiple")
    public CommonResult<Integer> deleteMultiple(@RequestBody List<String> ids) {
        return CommonResult.success(service.deleteMultiple(ids));
    }

    @ApiOperation("修改流域权重")
    @PostMapping("/update")
    public CommonResult<Integer> update(@RequestBody SsBasinRainStationWeightQuery query) {
        return CommonResult.success(service.update(query));
    }

    @ApiOperation("流域权重列表")
    @GetMapping("/list")
    public CommonResult<List<SsBasinRainStationWeight>> list(SsBasinRainStationWeightQuery query) {
        return CommonResult.success(service.list(query));
    }

    @ApiOperation("流域权重详情")
    @GetMapping("/detail")
    public CommonResult<SsBasinRainStationWeight> detail(@RequestParam("id") String id) {
        return CommonResult.success(service.detail(id));
    }
}
