package com.bixww.auth.sys.controller;


import com.bixww.auth.sys.dto.SysRolesClientsDto;
import com.bixww.auth.sys.query.SysRolesClientsQuery;
import com.bixww.auth.sys.service.SysRolesClientsService;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@Controller
@Api(tags = "sysRolesClients", description = "角色应用权限")
@RequestMapping(value = "/sysRolesClients")
public class SysRolesClientsController {

    @Autowired
    private SysRolesClientsService service;

    @ApiOperation(value = "展示用户信息")
    @ResponseBody
    @RequestMapping(value = "/list" , method = RequestMethod.GET)
    private CommonResult<List<SysRolesClientsDto>> list(SysRolesClientsQuery query){
        return CommonResult.success(service.list(query));
    }

    @ApiOperation(value = "通过id单个删除")
    @ResponseBody
    @RequestMapping(value = "/delete",method = RequestMethod.POST)
    private CommonResult<Integer> delete(@RequestBody SysRolesClientsQuery query){
        return CommonResult.success(service.delete(query));
    }

    @ApiOperation(value = "添加信息")
    @ResponseBody
    @RequestMapping(value = "/save",method = RequestMethod.POST)
    private CommonResult<Integer> save(@RequestBody SysRolesClientsQuery query){

//        List<SysRolesClients> SysRolesClientsDtos = service.list(sysRolesClientsDto.getRoleId());
//        if (SysRolesClientsDtos.size()>0){
//            return CommonResult.failed("该信息已存在");
//        }
        int insert = service.insert(query);
        if (insert == 0){
            return CommonResult.failed("该信息已存在");
        }
        return CommonResult.success(insert);
    }

    @ApiOperation(value = "批量删除")
    @ResponseBody
    @RequestMapping(value = "/deleteMultiple",method = RequestMethod.POST)
    private CommonResult<Integer> deleteMultiple(@RequestBody ArrayList<SysRolesClientsQuery> list){
        try {
            return CommonResult.success(service.deleteMultiple(list));
        } catch (Exception e) {
            return CommonResult.failed();
        }
    }

}
