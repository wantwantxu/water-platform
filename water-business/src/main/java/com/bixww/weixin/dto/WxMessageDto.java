package com.bixww.weixin.dto;

public class WxMessageDto {
   private String id;
   private String title;
   private String content;
   private String noticeType;

   public String getId() {
      return this.id;
   }

   public void setId(String id) {
      this.id = id;
   }

   public String getTitle() {
      return this.title;
   }

   public void setTitle(String title) {
      this.title = title;
   }

   public String getContent() {
      return this.content;
   }

   public void setContent(String content) {
      this.content = content;
   }

   public String getNoticeType() {
      return this.noticeType;
   }

   public void setNoticeType(String noticeType) {
      this.noticeType = noticeType;
   }
}
