package com.bixww.ss.controller;


import com.bixww.ss.dto.SsHexinzhouislandInfoDto;
import com.bixww.ss.model.SsHexinzhouislandInfo;
import com.bixww.ss.query.SsQuery;
import com.bixww.ss.service.SsHexinzhouislandInfoService;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping(value = "/ssHexinzhouislandInfo")
public class SsHexinzhouislandInfoController {

    @Autowired
    private SsHexinzhouislandInfoService ssHexinzhouislandInfoService;


    @ApiOperation("河心州表分页查询")
    @RequestMapping(value = "/list",method = RequestMethod.GET)
    @ResponseBody
    public CommonResult<List<SsHexinzhouislandInfo>> list(SsQuery query) {
        List<SsHexinzhouislandInfo> list = ssHexinzhouislandInfoService.list(query);
        return CommonResult.success(list);
    }

    @ApiOperation("河心州表删除信息")
    @RequestMapping(value = "/delete",method = RequestMethod.POST)
    public CommonResult<Integer> delete(@RequestBody SsQuery query){
        int count = ssHexinzhouislandInfoService.deleteById(query);
        return CommonResult.success(count);
    }

    @PostMapping("/deleteMultiple")
    @ApiOperation(value = "批量删除")
    @ResponseBody
    public CommonResult<Integer> deleteMultiple(@RequestBody ArrayList<String> ssidList){
        try {
            return CommonResult.success(ssHexinzhouislandInfoService.deleteMultiple(ssidList));
        } catch (Exception e) {
            return CommonResult.failed();
        }
    }

    @ApiOperation("河心州表添加信息")
    @RequestMapping(value = "/save",method = RequestMethod.POST)
    public CommonResult<Integer> insert(@RequestBody SsHexinzhouislandInfoDto ssHexinzhouislandInfoDto){
        int count = ssHexinzhouislandInfoService.insert(ssHexinzhouislandInfoDto);
        return CommonResult.success(count);
    }

    @ApiOperation("河心洲修改信息")
    @RequestMapping(value = "/update",method = RequestMethod.POST)
    public CommonResult<Integer> update(@RequestBody SsHexinzhouislandInfoDto ssHexinzhouislandInfoDto){
        int count = ssHexinzhouislandInfoService.update(ssHexinzhouislandInfoDto);
        return CommonResult.success(count);
    }

    @PostMapping("/exportData")
    @ApiOperation(value = "Excel导出")
    public void exportData(HttpServletResponse response, SsQuery stationQuery){
        ssHexinzhouislandInfoService.exportData(response,stationQuery);
    }

    @PostMapping(value = "/importExcel",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ApiOperation(value = "Excel导入")
    public CommonResult<Map<String, Object>> exportData1(@RequestPart("file")MultipartFile file){
        Map<String, Object> importData = ssHexinzhouislandInfoService.importData(file);
        return CommonResult.success(importData);
    }





}
