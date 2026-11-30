package com.bixww.weixin.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("ss_wx_user")
public class WxUser {
    @TableId(type = IdType.INPUT)
    private String openid;
    private String name;
    private Date created;
    private String status;
    private String company;
    private String mobile;
    private String idcard;
    private String nickname;
    private String headImgUrl;
    private String sex;
    private String country;
    private String province;
    private String city;
    private String appid;
    private Long subscribeTime;
    private boolean subscribe;
    private String unionid;
    private String remark;
    private String tagIds;
    private String subscribeScene;
    private String qrSceneStr;
}
