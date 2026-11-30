package com.bixww.weixin.dto;

import com.bixww.weixin.bo.WxUserDetails;
import me.chanjar.weixin.common.bean.WxOAuth2UserInfo;
import lombok.Data;

@Data
public class WxLoginDTO {
    private String token;
    private WxUserDetails userDetails;
    private WxOAuth2UserInfo oauthInfo;
}
