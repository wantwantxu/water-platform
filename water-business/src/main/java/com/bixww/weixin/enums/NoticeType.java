package com.bixww.weixin.enums;

public enum NoticeType {
   ALL("all"),
   SUBSCRIBE("subscribe"),
   REGISTER("register"),
   UNREGISTER("unregister"),
   UNSUBSCRIBE("unsubscribe");

   private String status;

   private NoticeType(String status) {
      this.status = status;
   }

   public String getStatus() {
      return this.status;
   }
}
