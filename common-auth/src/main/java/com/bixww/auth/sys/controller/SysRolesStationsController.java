package com.bixww.auth.sys.controller;
import com.bixww.auth.sys.dto.SysRolesStationsDto;
import com.bixww.auth.sys.query.SysRolesStationsQuery;
import com.bixww.auth.sys.query.SysUsersStationsQuery;
import com.bixww.auth.sys.service.SysRolesStationsService;
import com.bixww.auth.sys.service.SysUsersStationsService;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.Api;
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
@Api(tags = "sysRolesStations", description = "角色则站权限")
@RequestMapping(value = "/sysRolesStations")
public class SysRolesStationsController {

    @Autowired
    private SysUsersStationsService service;


    @Autowired
    private SysRolesStationsService sysRolesStationsService;

    @ApiOperation(value = "展示用户信息")
    @ResponseBody
    @RequestMapping(value = "/list" , method = RequestMethod.GET)
    public CommonResult<List<SysRolesStationsDto>> list(SysRolesStationsQuery query){
        return CommonResult.success(sysRolesStationsService.list(query));
    }

    @ApiOperation(value = "通过id单个删除")
    @ResponseBody
    @RequestMapping(value = "/delete",method = RequestMethod.POST)
    public CommonResult<Integer> delete(@RequestBody SysRolesStationsQuery query){
        return CommonResult.success(sysRolesStationsService.delete(query));
    }

    @ApiOperation(value = "添加信息")
    @ResponseBody
    @RequestMapping(value = "/save",method = RequestMethod.POST)
    public CommonResult<Integer> save(@RequestBody SysRolesStationsQuery query){

        Integer insert;
        try {
            insert = sysRolesStationsService.insert(query);
        }catch (Exception e){
            return CommonResult.failed("角色已拥有此测站权限");
        }
        return CommonResult.success(insert);
    }

    @ApiOperation(value = "更新信息")
    @ResponseBody
    @RequestMapping(value = "/updateById",method = RequestMethod.POST)
    public CommonResult<Integer> updateById(@RequestBody SysRolesStationsQuery query){
        Integer update;
        try {
             update = sysRolesStationsService.update(query);
        }catch (Exception e){
            return CommonResult.failed("该角色已拥有此测站权限");
        }
        return CommonResult.success(update);
    }

    @ApiOperation(value = "批量删除")
    @ResponseBody
    @RequestMapping(value = "/deleteMultiple",method = RequestMethod.POST)
    public CommonResult<Integer> deleteMultiple(@RequestBody ArrayList<SysRolesStationsQuery> list){
        try {
            return CommonResult.success(sysRolesStationsService.deleteMultiple(list));
        } catch (Exception e) {
            return CommonResult.failed();
        }
    }

}
