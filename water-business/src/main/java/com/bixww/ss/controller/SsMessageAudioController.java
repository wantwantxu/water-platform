package com.bixww.ss.controller;

import com.bixww.ss.dto.SsMessageAudioDto;
import com.bixww.ss.query.SsQuery;
import com.bixww.ss.service.SsMessageAudioService;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/ss/messageAudio")
public class SsMessageAudioController {


    @Autowired
    private SsMessageAudioService service;

    @ApiOperation("喇叭设备查询")
    @RequestMapping(value = "/list",method = RequestMethod.GET)
    @ResponseBody
    private CommonResult<List<SsMessageAudioDto>> list(SsQuery query) {
        return CommonResult.success(service.list(query));
    }

    @ApiOperation("喇叭删除信息")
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

    @ApiOperation("喇叭修改信息")
    @RequestMapping(value = "/update",method = RequestMethod.POST)
    public CommonResult<Integer> update(@RequestBody SsMessageAudioDto ssMessageAudioDto){
        int count = service.update(ssMessageAudioDto);
        return CommonResult.success(count);
    }

    @ApiOperation("喇叭新增信息")
    @RequestMapping(value = "/save",method = RequestMethod.POST)
    public CommonResult<Integer> insert(@RequestBody SsMessageAudioDto ssMessageAudioDto){
        int count = service.insert(ssMessageAudioDto);
        return CommonResult.success(count);
    }
}
