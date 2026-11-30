package com.bixww.sl.controller;


import com.bixww.sl.dto.StDayevRDto;
import com.bixww.sl.dto.StSoilRDto;
import com.bixww.sl.model.StDayevR;
import com.bixww.sl.model.StSoilR;
import com.bixww.sl.query.StQuery;
import com.bixww.sl.service.StDayevRService;
import com.bixww.xcommon.util.StringUtils;
import com.bixww.common.vo.CommonResult;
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
@RequestMapping(value = "/stdayev")
public class StDayevRController {

    @Autowired
    private StDayevRService stDayevRService;

    @ApiOperation("日蒸发量分页查询")
    @RequestMapping(value = "/list",method = RequestMethod.GET)
    @ResponseBody
    public CommonResult<List<StDayevR>> list(StQuery query) {
        return CommonResult.success(stDayevRService.list(query));
    }

    @ApiOperation("日蒸发量表删除信息")
    @RequestMapping(value = "/delete",method = RequestMethod.POST)
    public CommonResult<Integer> delete(@RequestBody StQuery query){
        if (StringUtils.isBlank(query.getStcd()) || StringUtils.isBlank(query.getTm())) {
            return CommonResult.failed(400, "测站编码和时间不能为空");
        }
        int count = stDayevRService.deleteById(query);
        return CommonResult.success(count);
    }

    @PostMapping("/deleteMultiple")
    @ApiOperation(value = "批量删除")
    @ResponseBody
    public CommonResult<Integer> deleteMultiple(@RequestBody ArrayList<String> ssidList){
        try {
            return CommonResult.success(stDayevRService.deleteMultiple(ssidList));
        } catch (Exception e) {
            return CommonResult.failed();
        }
    }

    @ApiOperation("日蒸发量表添加信息")
    @RequestMapping(value = "/save",method = RequestMethod.POST)
    public CommonResult<Integer> insert(@RequestBody StDayevRDto stDayevRDto){
        int count = stDayevRService.insert(stDayevRDto);
        return CommonResult.success(count);
    }

    @ApiOperation("日蒸发量表修改信息")
    @RequestMapping(value = "/update",method = RequestMethod.POST)
    public CommonResult<Integer> update(@RequestBody StDayevRDto stDayevRDto){
        int count = stDayevRService.update(stDayevRDto);
        return CommonResult.success(count);
    }

    @PostMapping("/exportData")
    @ApiOperation(value = "Excel导出")
    public void exportData(HttpServletResponse response, StQuery stationQuery){
        stDayevRService.exportData(response,stationQuery);
    }

    @PostMapping(value = "/importExcel",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ApiOperation(value = "Excel导入")
    public CommonResult<Map<String, Object>> exportData1(@RequestPart("file") MultipartFile file){
        Map<String, Object> importData = stDayevRService.importData(file);
        return CommonResult.success(importData);
    }

}
