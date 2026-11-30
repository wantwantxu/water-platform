package com.bixww.ss.controller;

import com.bixww.ss.dto.SsMessageWechatDto;
import com.bixww.ss.query.SsQuery;
import com.bixww.ss.service.SsMessageWechatService;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/ss/messageWechat")
public class SsMessageWechatController {

    @Autowired
    private SsMessageWechatService service;


    @ApiOperation("企业微信查询")
    @RequestMapping(value = "/list",method = RequestMethod.GET)
    @ResponseBody
    private CommonResult<List<SsMessageWechatDto>> list(SsQuery query) {
        return CommonResult.success(service.list(query));
    }

    @ApiOperation("企业微信删除信息")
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

    @ApiOperation("企业微信修改信息")
    @RequestMapping(value = "/update",method = RequestMethod.POST)
    public CommonResult<Integer> update(@RequestBody SsMessageWechatDto ssMessageWechatDto){
        int count = service.update(ssMessageWechatDto);
        return CommonResult.success(count);
    }

    @ApiOperation("企业微信新增信息")
    @RequestMapping(value = "/save",method = RequestMethod.POST)
    public CommonResult<Integer> insert(@RequestBody SsMessageWechatDto ssMessageCallDto){
        int count = service.insert(ssMessageCallDto);
        return CommonResult.success(count);
    }
}
