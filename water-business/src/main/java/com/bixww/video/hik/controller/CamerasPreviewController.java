package com.bixww.video.hik.controller;

import cn.hutool.json.JSONObject;
import com.bixww.video.hik.query.CamerasPreviewQuery;
import com.bixww.video.hik.service.CamerasPreviewService;
import com.bixww.xcommon.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.ArrayList;

@Controller
@Api(tags = "视频功能接口", description = "视频功能接口Controller")
@RequestMapping(value = "/hik/cameras")
public class CamerasPreviewController {

    @Autowired
    private CamerasPreviewService camerasPreviewService;

    @ApiOperation("获取监控点预览取流URLv2")
    @RequestMapping(value = "/preview/getUrl")
    @ResponseBody
    public CommonResult<JSONObject> getUrl(CamerasPreviewQuery query) {
        try {
            JSONObject url = camerasPreviewService.getUrl(query);
            return CommonResult.success(url);
        } catch (Exception e) {
            return CommonResult.failed(e.getMessage());
        }
    }

    @ApiOperation("查询对讲URL")
    @GetMapping(value = "/preview/getTalkUrl")
    @ResponseBody
    public CommonResult<JSONObject> getTalkUrl(CamerasPreviewQuery query) {
        try {
            JSONObject url = camerasPreviewService.getTalkUrl(query);
            return CommonResult.success(url);
        } catch (Exception e) {
            return CommonResult.failed(e.getMessage());
        }
    }

    @ApiOperation("抓拍")
    @GetMapping(value = "/preview/getPic")
    @ResponseBody
    public CommonResult<JSONObject> getPic(CamerasPreviewQuery query) {
        try {
            JSONObject url = camerasPreviewService.getPic(query);
            return CommonResult.success(url);
        } catch (Exception e) {
            return CommonResult.failed(e.getMessage());
        }
    }

    @ApiOperation("通过stcd获取url地址")
    @RequestMapping(value = "/preview/getUrlByStcd",method = RequestMethod.GET)
    @ResponseBody
    public CommonResult<ArrayList<JSONObject>> getVideoUrl(String stcd) {
        try {
            ArrayList<JSONObject> urlByStcd = camerasPreviewService.getUrlByStcd(stcd);
            return CommonResult.success(urlByStcd);
        } catch (Exception e) {
            return CommonResult.failed(e.getMessage());
        }
    }

    @ApiOperation("通过id获取url地址")
    @RequestMapping(value = "/preview/getUrlAddress",method = RequestMethod.GET)
    @ResponseBody
    public CommonResult<JSONObject> getVideoUrlAddress(String indexCode) {
        try {
            JSONObject url = camerasPreviewService.getUrlAddress(indexCode);
            return CommonResult.success(url);
        } catch (Exception e) {
            return CommonResult.failed(e.getMessage());
        }
    }

    @ApiOperation("通过indexCode获取V1系列url地址")
    @RequestMapping(value = "/preview/getV1Url",method = RequestMethod.GET)
    @ResponseBody
    public CommonResult<JSONObject> getVideoV1Url(String indexCode) {
        try {
            JSONObject url = camerasPreviewService.getv1Url(indexCode);
            return CommonResult.success(url);
        } catch (Exception e) {
            return CommonResult.failed(e.getMessage());
        }
    }
}
