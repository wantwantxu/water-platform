package com.bixww.ss.controller;

import com.bixww.ss.dto.SsMessageConfigDto;
import com.bixww.ss.query.SsMessageQuery;
import com.bixww.ss.query.SsQuery;
import com.bixww.ss.service.SsMessageConfigService;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/ss/messageConfig")
public class SsMessageConfigController {

    @Autowired
    private SsMessageConfigService service;


    @ApiOperation("人员配置查询")
    @RequestMapping(value = "/list",method = RequestMethod.GET)
    @ResponseBody
    private CommonResult<List<SsMessageConfigDto>> list(SsMessageQuery query) {
        return CommonResult.success(service.list(query));
    }

    @ApiOperation("人员配置删除信息")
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

    @ApiOperation("人员配置修改信息")
    @RequestMapping(value = "/update",method = RequestMethod.POST)
    public CommonResult<Integer> update(@RequestBody SsMessageConfigDto ssMessageConfigDto){
        int count = service.update(ssMessageConfigDto);
        return CommonResult.success(count);
    }

    @ApiOperation("人员配置新增信息")
    @RequestMapping(value = "/save",method = RequestMethod.POST)
    public CommonResult<Integer> insert(@RequestBody SsMessageConfigDto ssMessageConfigDto){
        int count = service.insert(ssMessageConfigDto);
        return CommonResult.success(count);
    }

    @ApiOperation("人员配置批量新增信息")
    @RequestMapping(value = "/saveAll",method = RequestMethod.POST)
    public CommonResult<Integer> insertAll(@RequestBody SsMessageConfigDto ssMessageConfigDto){
        Integer count = service.insertAll(ssMessageConfigDto);
        return CommonResult.success(count);
    }


    @ApiOperation("人员下拉查询")
    @RequestMapping(value = "/selectNameList",method = RequestMethod.POST)
    public CommonResult<List<String>> selectNameList(@RequestBody SsMessageConfigDto ssMessageConfigDto){
        List<String> list = service.selectNameList(ssMessageConfigDto);
        return CommonResult.success(list);
    }
}
