package com.bixww.video.tn.controller;

import com.bixww.video.tn.dto.GetAccessToken;
import com.bixww.video.tn.service.TnVideoService;
import com.bixww.xcommon.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;


@Api(tags = "视频接口")
@RequestMapping("/tn/video")
@RestController
public class TnVideoController {

    @Autowired
    private TnVideoService service;

    @ApiOperation("获取accessToken")
    @RequestMapping(value = "/getToken",method = RequestMethod.GET)
    public CommonResult<GetAccessToken> getUrl(){
        GetAccessToken accessToken = service.getToken();
        return CommonResult.success(accessToken);
    }
}
