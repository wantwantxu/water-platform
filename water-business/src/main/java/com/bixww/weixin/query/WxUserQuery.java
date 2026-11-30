package com.bixww.weixin.query;

import lombok.Data;

@Data
public class WxUserQuery {
    private String openid;
    private String name;
    private String mobile;
    private String status;
    private String tagId;
    private String subscribe;
}
