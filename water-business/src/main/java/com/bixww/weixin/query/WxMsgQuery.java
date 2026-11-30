package com.bixww.weixin.query;

public class WxMsgQuery {
   private String appid;
   private String msgTypes;
   private String openid;
   private String startTime;

   public String getAppid() {
      return this.appid;
   }

   public void setAppid(String appid) {
      this.appid = appid;
   }

   public String getOpenid() {
      return this.openid;
   }

   public void setOpenid(String openid) {
      this.openid = openid;
   }

   public String getMsgTypes() {
      return this.msgTypes;
   }

   public void setMsgTypes(String msgTypes) {
      this.msgTypes = msgTypes;
   }

   public String getStartTime() {
      return this.startTime;
   }

   public void setStartTime(String startTime) {
      this.startTime = startTime;
   }
}
