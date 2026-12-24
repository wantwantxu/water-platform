package com.bixww.ss.controller;

import com.bixww.common.vo.CommonResult;
import com.bixww.ss.service.SsMapFeatureService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@Api(tags = "mapFeature", description = "一张图通用图层要素")
@RequestMapping("/ss/mapFeature")
public class SsMapFeatureController {

    private final SsMapFeatureService service;

    public SsMapFeatureController(SsMapFeatureService service) {
        this.service = service;
    }

    @ApiOperation("按图层编码查询通用要素")
    @GetMapping("/list")
    public CommonResult<List<Map<String, Object>>> list(
            @RequestParam(value = "layerCode", required = false) Integer layerCode,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "addvcd", required = false) String addvcd,
            @RequestParam(value = "addvnm", required = false) String addvnm) {
        return CommonResult.success(service.list(layerCode, name, addvcd, addvnm));
    }
}
