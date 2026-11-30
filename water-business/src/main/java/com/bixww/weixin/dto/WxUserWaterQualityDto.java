package com.bixww.weixin.dto;

import lombok.Data;

@Data
public class WxUserWaterQualityDto {
    private String userId;
    private String userName;
    private String waterQualityId;
    private String waterQualityName;
    private String lgtd;
    private String lttd;
    private String type;
    private String message;
    private String tm;
}
