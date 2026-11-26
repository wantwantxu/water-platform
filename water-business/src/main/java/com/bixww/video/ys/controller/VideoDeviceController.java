package com.bixww.video.ys.controller;

import com.bixww.video.ys.dto.VideoDeviceDto;
import com.bixww.video.ys.dto.VideoDeviceStcdDto;
import com.bixww.video.ys.model.VideoDevice;
import com.bixww.video.ys.query.VideoQuery;
import com.bixww.video.ys.service.VideoDeviceService;
import com.bixww.xcommon.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * @author water-platform
 * @description 视频信息Controller
 */
@Controller
@Api(tags = "视频信息接口", description = "视频信息Controller")
@RequestMapping(value = "/ys/videoDevice")
public class VideoDeviceController {

    @Autowired
    private VideoDeviceService videoDeviceService;

    @ApiOperation("根据appKey和secret获取accessToken")
    @RequestMapping(value = "/listByStcd")
    @ResponseBody
    public CommonResult<List<VideoDeviceDto>> listByStcd(@RequestParam(name = "stcd") String stcd) {
        List<VideoDeviceDto> videoDeviceList = videoDeviceService.listByStcd(stcd);
        return CommonResult.success(videoDeviceList);
    }

    @ApiOperation("查询所有视频站点")
    @RequestMapping(value = "/list")
    @ResponseBody
    public CommonResult<List<VideoDeviceStcdDto>> list(VideoQuery query) {
        List<VideoDeviceStcdDto> videoDeviceList = videoDeviceService.list(query);
        return CommonResult.success(videoDeviceList);
    }

    @ApiOperation("查询河流视频站点")
    @RequestMapping(value = "/listByRvnm")
    @ResponseBody
    public CommonResult<List<VideoDeviceDto>> listByRvnm(VideoQuery query) {
        List<VideoDeviceDto> videoDeviceList = videoDeviceService.listByRvnm(query);
        return CommonResult.success(videoDeviceList);
    }
}
