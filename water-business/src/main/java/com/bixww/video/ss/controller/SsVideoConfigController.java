package com.bixww.video.ss.controller;
import com.bixww.video.ss.model.SsVideoConfig;
import com.bixww.video.ss.query.SsVideoQuery;
import com.bixww.video.ss.service.SsVideoConfigService;
import com.bixww.xcommon.vo.CommonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/ss/videoConfig")
public class SsVideoConfigController {


    @Autowired
    private SsVideoConfigService ssVideoConfigService;


    //获取视频的url
    @RequestMapping(value = "/getVideoUrl")
    @ResponseBody
    public CommonResult<SsVideoConfig> listNew(SsVideoQuery query) {
        SsVideoConfig ssVideoConfig = ssVideoConfigService.list(query);
        return CommonResult.success(ssVideoConfig);
    }

}
