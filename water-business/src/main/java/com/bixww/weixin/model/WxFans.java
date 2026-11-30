package com.bixww.weixin.model;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.bixww.common.util.JsonUtils;
import lombok.Data;
import me.chanjar.weixin.common.bean.WxOAuth2UserInfo;
import me.chanjar.weixin.mp.bean.result.WxMpUser;
import org.springframework.util.StringUtils;

import java.io.Serializable;
import java.util.Date;

/**
 * 微信粉丝
 */
@Data
@TableName("ss_wx_fans")
public class WxFans implements Serializable {

   private static final long serialVersionUID = 1L;
   @TableId(type = IdType.INPUT)
   private String openid;
   private String appid;
   private String phone;
   private String nickname;
   private int sex;
   private String city;
   private String province;
   private String headImgUrl;
   @JSONField(name = "subscribe_time")
   private Long subscribeTime;
   private boolean subscribe;
   private String unionid;
   private String remark;
   private String tagIds;
   private String subscribeScene;
   private String qrSceneStr;

   public WxFans() {
   }

   public WxFans(String openid) {
      this.openid = openid;
   }

   public WxFans(WxMpUser wxMpUser, String appid) {
      this.openid = wxMpUser.getOpenId();
      this.appid = appid;
      this.subscribe=wxMpUser.getSubscribe();
      if(wxMpUser.getSubscribe()){
         this.nickname = wxMpUser.getNickname();
         this.headImgUrl = wxMpUser.getHeadImgUrl();
         this.subscribeTime = wxMpUser.getSubscribeTime();
         this.unionid=wxMpUser.getUnionId();
         this.remark=wxMpUser.getRemark();
         this.tagIds=JSONObject.toJSONString(wxMpUser.getTagIds());
         this.subscribeScene=wxMpUser.getSubscribeScene();
         String qrScene =  wxMpUser.getQrScene();
         this.qrSceneStr= !StringUtils.hasText(qrScene) ? wxMpUser.getQrSceneStr() : qrScene;
      }
   }

   public WxFans(WxOAuth2UserInfo wxMpUser, String appid) {
      this.openid = wxMpUser.getOpenid();
      this.appid = appid;
      this.nickname = wxMpUser.getNickname();
      this.headImgUrl = wxMpUser.getHeadImgUrl();
      this.unionid=wxMpUser.getUnionId();
   }

   @Override
   public String toString() {
      return JsonUtils.objToJson(this);
   }
}
