package com.bixww.ss.controller;

import com.bixww.ss.dto.SsMessageTagDto;
import com.bixww.ss.query.SsQuery;
import com.bixww.ss.service.SsMessageTagService;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/ss/messageTag")
public class SsMessageTagController {
    @Autowired
    private SsMessageTagService service;


    @ApiOperation("用户标签查询")
    @RequestMapping(value = "/list",method = RequestMethod.GET)
    @ResponseBody
    private CommonResult<List<SsMessageTagDto>> list(SsQuery query) {
        return CommonResult.success(service.list(query));
    }

    @ApiOperation("用户标签删除信息")
    @RequestMapping(value = "/delete",method = RequestMethod.POST)
    public CommonResult<Integer> delete(@RequestBody SsQuery query){
        int count = service.deleteByID(query);
        return CommonResult.success(count);
    }

    @ApiOperation("用户标签修改信息")
    @RequestMapping(value = "/update",method = RequestMethod.POST)
    public CommonResult<Integer> update(@RequestBody SsMessageTagDto ssMessageTagDto){
        int count = service.update(ssMessageTagDto);
        return CommonResult.success(count);
    }

    @ApiOperation("用户标签新增信息")
    @RequestMapping(value = "/save",method = RequestMethod.POST)
    public CommonResult<Integer> insert(@RequestBody SsMessageTagDto ssMessageTagDto){
        int count = service.insert(ssMessageTagDto);
        return CommonResult.success(count);
    }
}
