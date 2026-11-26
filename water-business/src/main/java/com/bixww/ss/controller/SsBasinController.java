package com.bixww.ss.controller;

import com.bixww.ss.dto.SsBasinAreaRainfallDto;
import com.bixww.ss.model.SsBasin;
import com.bixww.ss.query.SsBasinAreaRainQuery;
import com.bixww.ss.query.SsBasinQuery;
import com.bixww.ss.service.SsBasinService;
import com.bixww.xcommon.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@Api(tags = "流域管理")
@RestController
@RequestMapping("/ss/basin")
public class SsBasinController {

    @Resource
    private SsBasinService service;

    @ApiOperation("新增流域")
    @PostMapping("/insert")
    public CommonResult<Integer> insert(@RequestBody SsBasinQuery query) {
        return CommonResult.success(service.insert(query));
    }

    @ApiOperation("删除流域")
    @PostMapping("/delete")
    public CommonResult<Integer> delete(@RequestBody SsBasinQuery query) {
        return CommonResult.success(service.delete(query.getId()));
    }

    @ApiOperation("批量删除流域")
    @PostMapping("/deleteMultiple")
    public CommonResult<Integer> deleteMultiple(@RequestBody List<String> ids) {
        return CommonResult.success(service.deleteMultiple(ids));
    }

    @ApiOperation("修改流域")
    @PostMapping("/update")
    public CommonResult<Integer> update(@RequestBody SsBasinQuery query) {
        return CommonResult.success(service.update(query));
    }

    @ApiOperation("流域列表")
    @GetMapping("/list")
    public CommonResult<List<SsBasin>> list(SsBasinQuery query) {
        return CommonResult.success(service.list(query));
    }

    @ApiOperation("按关键字搜索流域")
    @GetMapping("/search")
    public CommonResult<List<SsBasin>> search(@RequestParam(value = "keyword", required = false) String keyword) {
        return CommonResult.success(service.searchByKeyword(keyword));
    }

    @ApiOperation("流域详情")
    @GetMapping("/detail")
    public CommonResult<SsBasin> detail(@RequestParam("id") String id) {
        return CommonResult.success(service.detail(id));
    }

    @ApiOperation("按流域和时长计算面雨量")
    @PostMapping("/calcAreaRainfall")
    public CommonResult<List<SsBasinAreaRainfallDto>> calcAreaRainfall(@RequestBody SsBasinAreaRainQuery query) {
        return CommonResult.success(service.calcAreaRainfall(query));
    }
}
