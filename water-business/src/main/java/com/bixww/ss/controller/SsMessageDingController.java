package com.bixww.ss.controller;

import com.bixww.ss.dto.SsMessageDingDto;
import com.bixww.ss.query.SsQuery;
import com.bixww.ss.service.SsMessageDingService;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/ss/messageDing")
public class SsMessageDingController {

    @Autowired
    private SsMessageDingService service;


    @ApiOperation("钉钉机器人查询")
    @RequestMapping(value = "/list",method = RequestMethod.GET)
    @ResponseBody
    private CommonResult<List<SsMessageDingDto>> list(SsQuery query) {
        return CommonResult.success(service.list(query));
    }

    @ApiOperation("钉钉机器人删除信息")
    @RequestMapping(value = "/delete",method = RequestMethod.POST)
    public CommonResult<Integer> delete(@RequestBody SsQuery query){
        int count = service.deleteByID(query);
        return CommonResult.success(count);
    }

    @PostMapping("/deleteMultiple")
    @ApiOperation(value = "批量删除")
    @ResponseBody
    public CommonResult<Integer> deleteMultiple(@RequestBody ArrayList<String> idList){
        try {
            return CommonResult.success(service.deleteMultiple(idList));
        } catch (Exception e) {
            return CommonResult.failed();
        }
    }

    @ApiOperation("钉钉机器人修改信息")
    @RequestMapping(value = "/update",method = RequestMethod.POST)
    public CommonResult<Integer> update(@RequestBody SsMessageDingDto ssMessageDingDto){
        int count = service.update(ssMessageDingDto);
        return CommonResult.success(count);
    }

    @ApiOperation("钉钉机器人新增信息")
    @RequestMapping(value = "/save",method = RequestMethod.POST)
    public CommonResult<Integer> insert(@RequestBody SsMessageDingDto ssMessageDingDto){
        int count = service.insert(ssMessageDingDto);
        return CommonResult.success(count);
    }

}
