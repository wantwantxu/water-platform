package com.bixww.ss.controller;

import com.bixww.ss.dto.SsMessagePersonDto;
import com.bixww.ss.dto.SsMessageTagDto;
import com.bixww.ss.query.SsQuery;
import com.bixww.ss.service.SsMessagePersonService;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/ss/messagePerson")
public class SsMessagePersonController {

    @Autowired
    private SsMessagePersonService service;


    @ApiOperation("消息人员查询")
    @RequestMapping(value = "/list",method = RequestMethod.GET)
    @ResponseBody
    private CommonResult<List<SsMessagePersonDto>> list(SsQuery query) {
        return CommonResult.success(service.list(query));
    }

    @ApiOperation("消息人员删除信息")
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

    @ApiOperation("消息人员修改信息")
    @RequestMapping(value = "/update",method = RequestMethod.POST)
    public CommonResult<Integer> update(@RequestBody SsMessagePersonDto ssMessagePersonDto){
        int count = service.update(ssMessagePersonDto);
        return CommonResult.success(count);
    }

    @ApiOperation("消息人员新增信息")
    @RequestMapping(value = "/save",method = RequestMethod.POST)
    public CommonResult<Integer> insert(@RequestBody SsMessagePersonDto ssMessagePersonDto){
        int count = service.insert(ssMessagePersonDto);
        return CommonResult.success(count);
    }

    @ApiOperation("批量给用户打标签")
    @RequestMapping(value = "/batchTagging",method = RequestMethod.POST)
    public CommonResult<Integer> batchTagging(@RequestBody SsMessagePersonDto ssMessagePersonDto){
        int count = service.batchTagging(ssMessagePersonDto);
        return CommonResult.success(count);
    }

    @ApiOperation("批量移除用户标签")
    @RequestMapping(value = "/batchUnTagging",method = RequestMethod.POST)
    public CommonResult<Integer> batchUnTagging(@RequestBody SsMessagePersonDto ssMessagePersonDto){
        int count = service.batchUnTagging(ssMessagePersonDto);
        return CommonResult.success(count);
    }
}
