package com.bixww.ss.controller;

import com.bixww.ss.dto.SsRuleActDto;
import com.bixww.ss.query.SsRuleActQuery;
import com.bixww.ss.service.SsRuleActService;
import com.bixww.xcommon.util.TreeUtils;
import com.bixww.xcommon.vo.CommonResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping(value = "/ss/ruleAct")
public class SsRuleActController {

    @Autowired
    private SsRuleActService service;

    @ApiOperation("流量监控表分页查询")
    @RequestMapping(value = "/list",method = RequestMethod.GET)
    @ResponseBody
    private CommonResult<List<SsRuleActDto>> list(SsRuleActQuery query) throws IllegalAccessException {
        return CommonResult.success(TreeUtils.ListToTree(service.list(query)));
    }

    @ApiOperation("流量监控表查询stnm去重")
    @RequestMapping(value = "/listStnm",method = RequestMethod.GET)
    @ResponseBody
    private CommonResult<List<SsRuleActDto>> listStnm(SsRuleActQuery query){
        return CommonResult.success(service.listStnm(query));
    }

    @ApiOperation("流量监控表添加")
    @RequestMapping(value = "/save",method = RequestMethod.POST)
    @ResponseBody
    private CommonResult<Integer> save(@RequestBody SsRuleActDto ssRuleActDto){
        return CommonResult.success(service.save(ssRuleActDto));
    }

    @ApiOperation("流量监控表删除")
    @RequestMapping(value = "/delete",method = RequestMethod.POST)
    @ResponseBody
    private CommonResult<Integer> delete(@RequestBody SsRuleActDto ssRuleActDto){
        return CommonResult.success(service.delete(ssRuleActDto));
    }

    @ApiOperation("流量监控表更新")
    @RequestMapping(value = "/update",method = RequestMethod.POST)
    @ResponseBody
    private CommonResult<Integer> update(@RequestBody SsRuleActDto ssRuleActDto){
        return CommonResult.success(service.update(ssRuleActDto));
    }

    @ApiOperation("流量监控表批量删除")
    @RequestMapping(value = "/deleteMultiple",method = RequestMethod.POST)
    @ResponseBody
    private CommonResult<Integer> deleteMultiple(@RequestBody ArrayList<String> list){
        return CommonResult.success(service.deleteMultiple(list));
    }
}
