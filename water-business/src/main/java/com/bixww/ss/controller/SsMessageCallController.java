package com.bixww.ss.controller;

import com.bixww.ss.dto.SsMessageCallDto;
import com.bixww.ss.query.SsQuery;
import com.bixww.ss.service.SsMessageCallService;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/ss/messageCall")
public class SsMessageCallController {

    @Autowired
    private SsMessageCallService service;


    @ApiOperation("智能语音查询")
    @RequestMapping(value = "/list",method = RequestMethod.GET)
    @ResponseBody
    private CommonResult<List<SsMessageCallDto>> list(SsQuery query) {
        return CommonResult.success(service.list(query));
    }

    @ApiOperation("智能语音删除信息")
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

    @ApiOperation("智能语音修改信息")
    @RequestMapping(value = "/update",method = RequestMethod.POST)
    public CommonResult<Integer> update(@RequestBody SsMessageCallDto ssMessageCallDto){
        int count = service.update(ssMessageCallDto);
        return CommonResult.success(count);
    }

    @ApiOperation("智能语音新增信息")
    @RequestMapping(value = "/save",method = RequestMethod.POST)
    public CommonResult<Integer> insert(@RequestBody SsMessageCallDto ssMessageCallDto){
        int count = service.insert(ssMessageCallDto);
        return CommonResult.success(count);
    }
}
