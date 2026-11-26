package com.bixww.sl.controller;

import com.bixww.sl.dto.StSoilchBDto;
import com.bixww.sl.model.StSoilchB;
import com.bixww.sl.query.StQuery;
import com.bixww.sl.service.StSoilchBService;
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
@RequestMapping(value = "stsoilch")
public class StSoilchBController {

    @Autowired
    private StSoilchBService stSoilchBService;

    @ApiOperation("土壤墒情特征值分页查询")
    @RequestMapping(value = "/list",method = RequestMethod.GET)
    @ResponseBody
    public CommonResult<List<StSoilchB>> list(StQuery query) {
        return CommonResult.success(stSoilchBService.list(query));
    }

    @ApiOperation("土壤墒情特征值表删除信息")
    @RequestMapping(value = "/delete",method = RequestMethod.POST)
    public CommonResult<Integer> delete(@RequestBody StQuery query){
        int count = stSoilchBService.deleteById(query);
        return CommonResult.success(count);
    }

    @PostMapping("/deleteMultiple")
    @ApiOperation(value = "批量删除")
    @ResponseBody
    public CommonResult<Integer> deleteMultiple(@RequestBody ArrayList<String> ssidList){
        try {
            return CommonResult.success(stSoilchBService.deleteMultiple(ssidList));
        } catch (Exception e) {
            return CommonResult.failed();
        }
    }

    @ApiOperation("土壤墒情特征值表添加信息")
    @RequestMapping(value = "/save",method = RequestMethod.POST)
    public CommonResult<Integer> insert(@RequestBody StSoilchBDto stSoilchBDto){
        int count = stSoilchBService.insert(stSoilchBDto);
        return CommonResult.success(count);
    }

    @ApiOperation("土壤墒情特征值表修改信息")
    @RequestMapping(value = "/update",method = RequestMethod.POST)
    public CommonResult<Integer> update(@RequestBody StSoilchBDto stSoilchBDto){
        int count = stSoilchBService.update(stSoilchBDto);
        return CommonResult.success(count);
    }

    @PostMapping("/exportData")
    @ApiOperation(value = "Excel导出")
    public void exportData(HttpServletResponse response, StQuery stationQuery){
        stSoilchBService.exportData(response,stationQuery);
    }

    @PostMapping(value = "/importExcel",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ApiOperation(value = "Excel导入")
    public CommonResult<Map<String, Object>> exportData1(@RequestPart("file") MultipartFile file){
        Map<String, Object> importData = stSoilchBService.importData(file);
        return CommonResult.success(importData);
    }
}
