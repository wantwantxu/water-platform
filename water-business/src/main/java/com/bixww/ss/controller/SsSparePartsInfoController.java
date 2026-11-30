package com.bixww.ss.controller;

import com.bixww.ss.dto.SsSparePartsInfoDto;
import com.bixww.ss.model.SsSparePartsInfo;
import com.bixww.ss.query.SsBpbjQuery;
import com.bixww.ss.service.SsSparePartsInfoServive;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping(value = "/ssSparePartsInfo")
public class SsSparePartsInfoController {

    @Autowired
    private SsSparePartsInfoServive servive;

    /**
     * 条件查询
     * @param query
     * @return
     */
    @RequestMapping(value = "/list",method = RequestMethod.GET)
    @ResponseBody
    private CommonResult<List<SsSparePartsInfo>> list(SsBpbjQuery query){
        List<SsSparePartsInfo> list = servive.list(query);
        return CommonResult.success(list);
    }

    /**
     * 添加
     * @param ssSparePartsInfoDto
     * @return
     */
    @RequestMapping(value = "/insert",method = RequestMethod.POST)
    @ResponseBody
    private CommonResult<Integer> save(@RequestBody SsSparePartsInfoDto ssSparePartsInfoDto){
        int count = servive.save(ssSparePartsInfoDto);
        return CommonResult.success(count);
    }

    /**
     * 单个删除
     * @param query
     * @return
     */
    @RequestMapping(value = "/delete",method = RequestMethod.POST)
    @ResponseBody
    private CommonResult<Integer> delete(@RequestBody SsBpbjQuery query){
        int count = servive.delete(query);
        return CommonResult.success(count);
    }

    /**
     * 修改
     * @param ssSparePartsInfoDto
     * @return
     */
    @RequestMapping(value = "/update",method = RequestMethod.POST)
    @ResponseBody
    private CommonResult<Integer> update(@RequestBody SsSparePartsInfoDto ssSparePartsInfoDto){
        int count = servive.update(ssSparePartsInfoDto);
        return CommonResult.success(count);
    }

    /**
     * 删除多项
     */
    @PostMapping("/deleteMultiple")
    @ResponseBody
    public CommonResult<Integer> deleteMultiple(@RequestBody ArrayList<String> ruleList){
        try {
            return CommonResult.success(servive.deleteMultiple(ruleList));
        } catch (Exception e) {
            return CommonResult.failed();
        }
    }

    /**
     * excel导出
     * @param response
     * @param query
     */
   @RequestMapping(value = "/exportData",method = RequestMethod.POST)
    @ApiOperation(value = "Excel导出")
    public void exportData(HttpServletResponse response, SsBpbjQuery query){
        servive.exportData(response,query);
    }

    /**
     * excel导入
     * @param file
     * @return
     */
    @RequestMapping(value = "/importData",method = RequestMethod.POST)
    @ApiOperation(value = "Excel导入")
    @ResponseBody
    public CommonResult<Map<String, Object>> importData(@RequestPart("file") MultipartFile file){
        Map<String, Object> importData = servive.importData(file);
        return CommonResult.success(importData);
    }
}
