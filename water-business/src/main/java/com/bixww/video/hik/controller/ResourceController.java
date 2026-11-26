package com.bixww.video.hik.controller;

import cn.hutool.json.JSONObject;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.bixww.video.hik.query.ResourcesByParamsQuery;
import com.bixww.video.hik.service.ResourceService;
import com.bixww.xcommon.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@Api(tags = "资源信息接口", description = "资源信息接口Controller")
@RequestMapping(value = "/hik/resource")
public class ResourceController {
    @Autowired
    private ResourceService resourceService;


    @ApiOperation("查询资源列表v2")
    @RequestMapping(value = "/listPage")
    @ResponseBody
    public CommonResult<JSONObject> listPage(ResourcesByParamsQuery query) {
        try {
            JSONObject url = resourceService.listPage(query);
            return CommonResult.success(url);
        } catch (Exception e) {
            return CommonResult.failed(e.getMessage());
        }
    }

    @ApiOperation("分页获取监控点资源")
    @RequestMapping(value = "/listCameras",method = RequestMethod.GET)
    @ResponseBody
    public String listRegionIndexCodeV1(ResourcesByParamsQuery query){
        try {
            JSONObject object = resourceService.listCameras(query);
            return JSON.toJSONString(object, SerializerFeature.PrettyFormat,
                    SerializerFeature.WriteMapNullValue);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
