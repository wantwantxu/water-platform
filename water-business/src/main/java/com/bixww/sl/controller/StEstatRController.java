package com.bixww.sl.controller;

import com.bixww.sl.dto.StDayevRDto;
import com.bixww.sl.dto.StEstatRDto;
import com.bixww.sl.model.StEstatR;
import com.bixww.sl.query.StQuery;
import com.bixww.sl.service.StDayevRService;
import com.bixww.sl.service.StEstatRService;
import com.bixww.xcommon.vo.CommonResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/stestat")
public class StEstatRController {

    @Autowired
    private StEstatRService stEstatRService;

    @ApiOperation("日蒸发量分页查询")
    @RequestMapping(value = "/list",method = RequestMethod.GET)
    @ResponseBody
    public CommonResult<List<StEstatR>> list(StQuery query) {
        return CommonResult.success(stEstatRService.list(query));
    }

    @ApiOperation("日蒸发量表删除信息")
    @RequestMapping(value = "/delete",method = RequestMethod.POST)
    public CommonResult<Integer> delete(@RequestBody StQuery query){
        int count = stEstatRService.deleteById(query);
        return CommonResult.success(count);
    }

    @PostMapping("/deleteMultiple")
    @ApiOperation(value = "批量删除")
    @ResponseBody
    public CommonResult<Integer> deleteMultiple(@RequestBody ArrayList<String> ssidList){
        try {
            return CommonResult.success(stEstatRService.deleteMultiple(ssidList));
        } catch (Exception e) {
            return CommonResult.failed();
        }
    }

    @ApiOperation("日蒸发量表添加信息")
    @RequestMapping(value = "/save",method = RequestMethod.POST)
    public CommonResult<Integer> insert(@RequestBody StEstatRDto stEstatRDto){
        int count = stEstatRService.insert(stEstatRDto);
        return CommonResult.success(count);
    }

    @ApiOperation("日蒸发量表修改信息")
    @RequestMapping(value = "/update",method = RequestMethod.POST)
    public CommonResult<Integer> update(@RequestBody StEstatRDto stEstatRDto){
        int count = stEstatRService.update(stEstatRDto);
        return CommonResult.success(count);
    }

    @PostMapping("/exportData")
    @ApiOperation(value = "Excel导出")
    public void exportData(HttpServletResponse response, StQuery stationQuery){
        stEstatRService.exportData(response,stationQuery);
    }

    @PostMapping(value = "/importExcel",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ApiOperation(value = "Excel导入")
    public CommonResult<Map<String, Object>> exportData1(@RequestPart("file") MultipartFile file){
        Map<String, Object> importData = stEstatRService.importData(file);
        return CommonResult.success(importData);
    }
}
