package com.bixww.auth.sys.controller;


import com.bixww.auth.sys.convert.SysUsersStationsConvert;
import com.bixww.auth.sys.dto.SysUsersStationsDto;
import com.bixww.auth.sys.model.SysUsersStations;
import com.bixww.auth.sys.query.SysUsersStationsQuery;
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
@Api(tags = "sysUsersStations", description = "sys_users_stations")
@RequestMapping(value = "/sysUsersStations")
public class SysUsersStationsController {

    @Autowired
    private SysUsersStationsService service;

    @ApiOperation(value = "展示用户信息")
    @ResponseBody
    @RequestMapping(value = "/list" , method = RequestMethod.GET)
    private CommonResult<List<SysUsersStationsDto>> list(SysUsersStationsQuery query){
        return CommonResult.success(service.list(query));
    }

    @ApiOperation(value = "通过id单个删除")
    @ResponseBody
    @RequestMapping(value = "/delete",method = RequestMethod.POST)
    private CommonResult<Integer> delete(@RequestBody SysUsersStationsQuery query){
        return CommonResult.success(service.deleteById(query));
    }

    @ApiOperation(value = "添加信息")
    @ResponseBody
    @RequestMapping(value = "/save",method = RequestMethod.POST)
    private CommonResult<Integer> save(@RequestBody SysUsersStationsQuery query){

        List<SysUsersStations> sysUsersStationsDtos = service.listSelect(query);
        if (sysUsersStationsDtos.size()>0){
            return CommonResult.failed("该信息已存在");
        }
        return CommonResult.success(service.insert(SysUsersStationsConvert.INSTANCE.convert(query)));
    }

    @ApiOperation(value = "更新信息")
    @ResponseBody
    @RequestMapping(value = "/updateById",method = RequestMethod.POST)
    private CommonResult<Integer> updateById(@RequestBody SysUsersStations query){
        return CommonResult.success(service.updateById(query));
    }

    @ApiOperation(value = "批量删除")
    @ResponseBody
    @RequestMapping(value = "/deleteMultiple",method = RequestMethod.POST)
    private CommonResult<Integer> deleteMultiple(@RequestBody ArrayList<String> list){
        try {
            return CommonResult.success(service.deleteMultiple(list));
        } catch (Exception e) {
            return CommonResult.failed();
        }
    }

}
