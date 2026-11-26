package com.bixww.video.hik.controller;

import cn.hutool.json.JSONObject;
import com.bixww.video.hik.query.CamerasPreviewQuery;
import com.bixww.video.hik.query.RegionIndexCodeQuery;
import com.bixww.video.hik.query.SubRegionsQuery;
import com.bixww.video.hik.service.RegionsService;
import com.bixww.xcommon.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@Api(tags = "获取区域信息接口", description = "获取区域信息接口Controller")
@RequestMapping(value = "/hik/regions")
public class RegionsController {

    @Autowired
    private RegionsService regionsService;


    @ApiOperation("根区域")
    @RequestMapping(value = "/root")
    @ResponseBody
    public CommonResult<JSONObject> root(CamerasPreviewQuery query) {
        try {
            JSONObject url = regionsService.root();
            return CommonResult.success(url);
        } catch (Exception e) {
            return CommonResult.failed(e.getMessage());
        }
    }

    @ApiOperation("查询区域信息列表v2")
    @RequestMapping(value = "/listSubResources",method = RequestMethod.GET)
    @ResponseBody
    public CommonResult<String> listPage(SubRegionsQuery query) throws Exception {
        int count = regionsService.listRegionPage(query);
        if(count != 0){
            return CommonResult.success("同步成功");
        }else {
            return CommonResult.failed("同步失败");
        }
    }

    @ApiOperation("查询区域信息列表v2")
    @RequestMapping(value = "/listRegionIndexCode",method = RequestMethod.GET)
    @ResponseBody
    public CommonResult<JSONObject> listRegionIndexCode(RegionIndexCodeQuery query){
        try {
            JSONObject object = regionsService.listRegionIndexCode(query);
            return CommonResult.success(object);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @ApiOperation("查询区域信息列表v1")
    @RequestMapping(value = "/listRegionIndexCodeV1",method = RequestMethod.GET)
    @ResponseBody
    public CommonResult<JSONObject> listRegionIndexCodeV1(RegionIndexCodeQuery query){
        try {
            JSONObject object = regionsService.listRegionIndexCodeV1(query);
            return CommonResult.success(object);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @ApiOperation("递归同步组织和摄像头")
    @RequestMapping(value = "/syncHierarchyWithCameras",method = RequestMethod.POST)
    @ResponseBody
    public CommonResult<JSONObject> syncHierarchyWithCameras(){
        try {
            JSONObject object = regionsService.syncHierarchyWithCameras();
            return CommonResult.success(object);
        } catch (Exception e) {
            return CommonResult.failed(e.getMessage());
        }
    }
}
