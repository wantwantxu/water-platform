package com.bixww.meteo.controller;

import com.bixww.common.vo.CommonResult;
import com.bixww.meteo.service.MeteoApiService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 降雨网格：三方气象 API 对接。
 */
@Api(tags = "降雨网格-三方气象API")
@RestController
@RequestMapping("/meteo/api")
public class MeteoApiController {

    private final MeteoApiService meteoApiService;

    public MeteoApiController(MeteoApiService meteoApiService) {
        this.meteoApiService = meteoApiService;
    }

    @ApiOperation("数据源任务列表")
    @GetMapping("/list")
    public CommonResult<List<Map<String, Object>>> list() {
        return CommonResult.success(meteoApiService.list());
    }

    @ApiOperation("保存数据源任务")
    @PostMapping("/save")
    public CommonResult<Integer> save(@RequestBody Map<String, Object> src) {
        return CommonResult.success(meteoApiService.save(src));
    }

    @ApiOperation("删除数据源任务")
    @PostMapping("/delete")
    public CommonResult<Integer> delete(@RequestBody Map<String, Object> src) {
        return CommonResult.success(meteoApiService.delete(src));
    }

    @ApiOperation("启用/暂停任务")
    @PostMapping("/toggle")
    public CommonResult<Integer> toggle(@RequestBody Map<String, Object> src) {
        return CommonResult.success(meteoApiService.toggle(src));
    }

    @ApiOperation("测试连接并预览数据（真实调用平台接口）")
    @PostMapping("/test")
    public CommonResult<Map<String, Object>> test(@RequestBody Map<String, Object> src) {
        return CommonResult.success(meteoApiService.test(src));
    }
}
