package com.bixww.ss.controller;

import com.bixww.ss.dto.SsMessageMailDto;
import com.bixww.ss.query.SsQuery;
import com.bixww.ss.service.SsMessageMailService;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/ss/messageMail")
public class SsMessageMailController {

    @Autowired
    private SsMessageMailService service;


    @ApiOperation("邮箱查询")
    @RequestMapping(value = "/list",method = RequestMethod.GET)
    @ResponseBody
    private CommonResult<List<SsMessageMailDto>> list(SsQuery query) {
        return CommonResult.success(service.list(query));
    }

    @ApiOperation("邮箱删除信息")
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

    @ApiOperation("邮箱修改信息")
    @RequestMapping(value = "/update",method = RequestMethod.POST)
    public CommonResult<Integer> update(@RequestBody SsMessageMailDto ssMessageMailDto){
        int count = service.update(ssMessageMailDto);
        return CommonResult.success(count);
    }

    @ApiOperation("邮箱新增信息")
    @RequestMapping(value = "/save",method = RequestMethod.POST)
    public CommonResult<Integer> insert(@RequestBody SsMessageMailDto ssMessageMailDto){
        int count = service.insert(ssMessageMailDto);
        return CommonResult.success(count);
    }
}
