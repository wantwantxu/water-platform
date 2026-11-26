package com.bixww.video.sn.service;


import com.bixww.video.ss.model.SsVideoStcd;

public interface TokenService {

    String getToken();

    String getVideoList(String token, SsVideoStcd ssVideoStcd);

    String getVideoAddress(String token,String videoList);
}
