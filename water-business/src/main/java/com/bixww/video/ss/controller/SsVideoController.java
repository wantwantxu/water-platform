package com.bixww.video.ss.controller;

import com.bixww.video.ss.dto.SsVideoDto;
import com.bixww.video.ss.model.SsVideo;
import com.bixww.video.ss.query.SsVideoQuery;
import com.bixww.video.ss.service.SsVideoService;
import com.bixww.video.ss.service.SsVideoStcdService;
import com.bixww.xcommon.vo.CommonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/ss/video")
public class SsVideoController {

    @Autowired
    private SsVideoService ssVideoService;

    @Autowired
    private SsVideoStcdService ssVideoStcdService;

    @RequestMapping(value = "/list")
    @ResponseBody
    public CommonResult<List<SsVideo>> list(SsVideoQuery query) {
        List<SsVideo> list = ssVideoService.list(query);
        return CommonResult.success(list);
    }

    @RequestMapping(value = "/listWithStation")
    @ResponseBody
    public CommonResult<List<SsVideoDto>> listWithStation(SsVideoQuery query) {
        List<SsVideoDto> list = ssVideoService.listWithStation(query);
        return CommonResult.success(list);
    }
    /**
     * 关联测站
     * @param query
     * @return
     */
    @RequestMapping(value = "/update")
    @ResponseBody
    public CommonResult<Integer> insert(SsVideoQuery query) {
        return CommonResult.success(ssVideoStcdService.update(query));
    }

    /**
     * 取消关联
     * @param query
     * @return
     */
    @RequestMapping(value = "/delStation")
    @ResponseBody
    public CommonResult<Integer> del(SsVideoQuery query){
        return CommonResult.success(ssVideoStcdService.delete(query));
    }

}
