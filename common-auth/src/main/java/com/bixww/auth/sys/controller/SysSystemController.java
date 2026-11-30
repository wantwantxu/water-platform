package com.bixww.auth.sys.controller;

import com.bixww.auth.sys.dto.SysSystemDto;
import com.bixww.auth.sys.model.SysSystem;
import com.bixww.auth.sys.query.SysSystemQuery;
import com.bixww.auth.sys.service.SysSystemService;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 系统管理Controller
 */
@Controller
@Api(tags = "sysSystem", description = "系统管理")
@RequestMapping(value = "/sysSystem")
public class SysSystemController {

    @Autowired
    private SysSystemService sysSystemService;

    @ApiOperation("系统列表查询")
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    @ResponseBody
    public CommonResult<List<SysSystem>> list(SysSystemQuery query) {
        List<SysSystem> list = sysSystemService.list(query);
        return CommonResult.success(list);
    }

    @ApiOperation("查询全部启用的系统（供下拉选择）")
    @RequestMapping(value = "/listAll", method = RequestMethod.GET)
    @ResponseBody
    public CommonResult<List<SysSystem>> listAll() {
        List<SysSystem> list = sysSystemService.listAll();
        return CommonResult.success(list);
    }

    @ApiOperation("系统新增")
    @RequestMapping(value = "/save", method = RequestMethod.POST)
    @ResponseBody
    public CommonResult<Integer> save(@RequestBody SysSystemDto sysSystemDto) {
        int count = sysSystemService.insert(sysSystemDto);
        return CommonResult.success(count);
    }

    @ApiOperation("系统删除")
    @RequestMapping(value = "/delete", method = RequestMethod.POST)
    @ResponseBody
    public CommonResult<Integer> delete(@RequestBody SysSystemQuery query) {
        int count = sysSystemService.delete(query);
        return CommonResult.success(count);
    }

    @ApiOperation("批量删除系统")
    @PostMapping("/deleteMultiple")
    @ResponseBody
    public CommonResult<Integer> deleteMultiple(@RequestBody ArrayList<String> systemList) {
        try {
            return CommonResult.success(sysSystemService.deleteMultiple(systemList));
        } catch (Exception e) {
            return CommonResult.failed();
        }
    }

    @ApiOperation("系统修改")
    @RequestMapping("/update")
    @ResponseBody
    public CommonResult<Integer> update(@RequestBody SysSystemDto sysSystemDto) {
        int count = sysSystemService.update(sysSystemDto);
        return CommonResult.success(count);
    }
}
