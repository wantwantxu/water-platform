package com.bixww.video.hik.controller;

import cn.hutool.json.JSONObject;
import com.bixww.video.hik.query.ResourcesByParamsQuery;
import com.bixww.video.hik.service.RegionsService;
import com.bixww.video.hik.service.ResourceService;
import com.bixww.video.ss.model.SsVideo;
import com.bixww.video.ss.service.SsVideoService;
import com.bixww.video.ys.utils.VideoParser;
import com.bixww.xcommon.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

@Controller
@Api(tags = "初始化", description = "资源数据初始化")
@RequestMapping(value = "/hik/init")
public class InitController {
    @Autowired
    private ResourceService resourceService;
    @Autowired
    private SsVideoService ssVideoService;
    @Autowired
    private RegionsService regionsService;


    @ApiOperation("初始化摄像头")
    @RequestMapping(value = "/initCameras")
    @ResponseBody
    public CommonResult<Integer> initCameras() {
        try {
            ResourcesByParamsQuery query = new ResourcesByParamsQuery();
            query.setPageNo(1);
            query.setPageSize(1000);
            JSONObject list = resourceService.listPage(query);
            List<SsVideo> ssVideoList = VideoParser.parseFromJsonObject(list);
            int result = ssVideoService.batchInsert(ssVideoList);
            return CommonResult.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return CommonResult.failed(e.getMessage());
        }
    }

    @ApiOperation("递归同步组织层级与摄像头（全量覆盖）")
    @RequestMapping(value = "/syncHierarchyWithCameras", method = RequestMethod.POST)
    @ResponseBody
    public CommonResult<JSONObject> syncHierarchyWithCameras() {
        try {
            JSONObject result = regionsService.syncHierarchyWithCameras();
            return CommonResult.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return CommonResult.failed(e.getMessage());
        }
    }

}
