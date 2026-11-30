package com.bixww.weixin.service;

import me.chanjar.weixin.common.error.WxErrorException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;

public interface MsgReplyService {
   Logger logger = LoggerFactory.getLogger(MsgReplyService.class);

   boolean tryAutoReply(String var1, boolean var2, String var3, String var4);

   default void reply(String toUser, String replyType, String replyContent) {
      try {
         this.replyOrThrow(toUser, replyType, replyContent);
      } catch (Exception var5) {
         logger.error("自动回复出错：", var5);
      }

   }

   default void replyOrThrow(String toUser, String replyType, String replyContent) throws WxErrorException {
      if (!isSupportedReplyType(replyType)) {
         throw new IllegalArgumentException("不支持的回复类型: " + replyType);
      }
      if ("text".equals(replyType)) {
         this.replyText(toUser, replyContent);
      } else if ("image".equals(replyType)) {
         this.replyImage(toUser, replyContent);
      } else if ("voice".equals(replyType)) {
         this.replyVoice(toUser, replyContent);
      } else if ("video".equals(replyType)) {
         this.replyVideo(toUser, replyContent);
      } else if ("music".equals(replyType)) {
         this.replyMusic(toUser, replyContent);
      } else if ("news".equals(replyType)) {
         this.replyNews(toUser, replyContent);
      } else if ("mpnews".equals(replyType)) {
         this.replyMpNews(toUser, replyContent);
      } else if ("wxcard".equals(replyType)) {
         this.replyWxCard(toUser, replyContent);
      } else if ("miniprogrampage".equals(replyType)) {
         this.replyMiniProgram(toUser, replyContent);
      } else if ("msgmenu".equals(replyType)) {
         this.replyMsgMenu(toUser, replyContent);
      }
   }

   default boolean isSupportedReplyType(String replyType) {
      return Arrays.asList("text", "image", "voice", "video", "music", "news", "mpnews",
              "wxcard", "miniprogrampage", "msgmenu").contains(replyType);
   }

   void replyText(String var1, String var2) throws WxErrorException;

   void replyImage(String var1, String var2) throws WxErrorException;

   void replyVoice(String var1, String var2) throws WxErrorException;

   void replyVideo(String var1, String var2) throws WxErrorException;

   void replyMusic(String var1, String var2) throws WxErrorException;

   void replyNews(String var1, String var2) throws WxErrorException;

   void replyMpNews(String var1, String var2) throws WxErrorException;

   void replyWxCard(String var1, String var2) throws WxErrorException;

   void replyMiniProgram(String var1, String var2) throws WxErrorException;

   void replyMsgMenu(String var1, String var2) throws WxErrorException;
}
