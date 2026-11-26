package com.bixww.video.sn.controller;


import com.bixww.video.sn.service.TokenService;
import com.bixww.video.ss.model.SsVideoStcd;
import com.bixww.video.ss.query.SsVideoQuery;
import com.bixww.video.ss.service.SsVideoStcdService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("/sn/video")
@RestController
public class VideoController {

    @Autowired
    private SsVideoStcdService ssVideoStcdService;

    @Autowired
    private TokenService tokenService;

    @RequestMapping("/listByStcd")
    public String listByStcd(SsVideoQuery query){
        String token = tokenService.getToken();
        SsVideoStcd SsVideoStcd = ssVideoStcdService.list(query);
        if (SsVideoStcd == null){
            return "不存在该站信息";
        }
        String videoList = tokenService.getVideoList(token, SsVideoStcd);
        String videoAddress = tokenService.getVideoAddress(token, videoList);
        return videoAddress;
    }

}
