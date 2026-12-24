package com.bixww.meteo.controller;

import com.bixww.common.vo.CommonResult;
import com.bixww.meteo.service.MeteoNcService;
import com.bixww.meteo.service.MeteoNcService.ParseResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 降雨网格：本地 NetCDF(.nc) 文件解析引擎。
 */
@Api(tags = "降雨网格-本地NC解析")
@RestController
@RequestMapping("/meteo/nc")
public class MeteoNcController {

    private final MeteoNcService meteoNcService;

    public MeteoNcController(MeteoNcService meteoNcService) {
        this.meteoNcService = meteoNcService;
    }

    @ApiOperation("读取解析规则（单行）")
    @GetMapping("/rule")
    public CommonResult<Map<String, Object>> getRule() {
        return CommonResult.success(meteoNcService.getRule());
    }

    @ApiOperation("保存解析规则")
    @PostMapping("/rule")
    public CommonResult<Integer> saveRule(@RequestBody Map<String, Object> rule) {
        return CommonResult.success(meteoNcService.saveRule(rule));
    }

    @ApiOperation("立即解析单个文件（服务端绝对路径）")
    @PostMapping("/parse")
    public CommonResult<ParseResult> parse(@RequestBody Map<String, String> body) {
        try {
            return CommonResult.success(meteoNcService.parseByPath(body == null ? null : body.get("path")));
        } catch (IllegalArgumentException e) {
            return CommonResult.failed(e.getMessage());
        }
    }

    @ApiOperation("扫描规则目录并解析全部匹配的 .nc 文件")
    @PostMapping("/scan")
    public CommonResult<List<ParseResult>> scan() {
        try {
            return CommonResult.success(meteoNcService.scan());
        } catch (IllegalArgumentException e) {
            return CommonResult.failed(e.getMessage());
        }
    }

    @ApiOperation("解析日志列表")
    @GetMapping("/logs")
    public CommonResult<List<Map<String, Object>>> logs() {
        return CommonResult.success(meteoNcService.logs());
    }
}
