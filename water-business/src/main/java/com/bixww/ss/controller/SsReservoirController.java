package com.bixww.ss.controller;

import com.bixww.ss.dto.SsReservoirDto;
import com.bixww.ss.query.SsReservoirQuery;
import com.bixww.ss.service.SsReservoirService;
import com.bixww.xcommon.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Api(tags = "水库扩展信息")
@RestController
@RequestMapping(value = "/ss/reservoir")
public class SsReservoirController {

    @Resource
    private SsReservoirService service;

    @ApiOperation("删除")
    @PostMapping("/delete")
    public CommonResult<Integer> delete(@RequestBody SsReservoirQuery query){
        int count =service.delete(query);
        return CommonResult.success(count);
    }

    @ApiOperation("批量删除")
    @PostMapping("/deleteMultiple")
    public CommonResult<Integer> deleteMultiple(@RequestBody List<String> stcdList){
        try {
            return CommonResult.success(service.deleteMultiple((ArrayList<String>) stcdList));
        } catch (Exception e) {
            return CommonResult.failed();
        }
    }

    @ApiOperation("修改")
    @PostMapping("/update")
    public CommonResult<Integer> update(@RequestBody SsReservoirDto ssReservoirDto){
        int count = service.update(ssReservoirDto);
        return CommonResult.success(count);
    }

    @ApiOperation("根据stnm查询")
    @GetMapping("/getOne")
    public CommonResult<List<SsReservoirDto>> getOne(SsReservoirQuery query){
        List<SsReservoirDto> getOne = service.getOne(query);
        return CommonResult.success(getOne);
    }

    @ApiOperation("Excel导出")
    @PostMapping("/exportData")
    public void exportData(HttpServletResponse response, SsReservoirQuery query){
        service.exportData(response,query);
    }
}
