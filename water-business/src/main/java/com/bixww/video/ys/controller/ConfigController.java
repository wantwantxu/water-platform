package com.bixww.video.ys.controller;

import com.bixww.video.ys.dto.GetTokenDto;
import com.bixww.video.ys.model.VideoDevice;
import com.bixww.video.ys.service.ConfigService;
import com.bixww.video.ys.service.VideoDeviceService;
import com.bixww.xcommon.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;


/**
 * @author water-platform
 * @description 萤石云配置Controller
 */
@RestController
@Api(tags = "萤石云配置接口", description = "萤石云配置Controller")
@RequestMapping(value = "/ys/config")
public class ConfigController {
    @Autowired
    private ConfigService configService;

    @ApiOperation("根据appKey和secret获取accessToken")
    @RequestMapping(value = "/getToken")
    @ResponseBody
    public CommonResult<GetTokenDto> getToken() {
        GetTokenDto getTokenDto = configService.getToken();
        return CommonResult.success(getTokenDto);
    }

    @ApiOperation("根据appKey和secret获取accessToken")
    @RequestMapping(value = "/getSelfToken")
    @ResponseBody
    public CommonResult<GetTokenDto> getSelfToken() {
        GetTokenDto getTokenDto = configService.getSelfToken();
        return CommonResult.success(getTokenDto);
    }
}
