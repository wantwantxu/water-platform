package com.bixww.weixin.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.bixww.weixin.config.TaskExcutor;
import com.bixww.weixin.model.MsgReplyRule;
import com.bixww.weixin.model.WxMsg;
import com.bixww.weixin.service.MsgReplyRuleService;
import com.bixww.weixin.service.MsgReplyService;
import com.bixww.weixin.service.WxMsgService;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.TimeUnit;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.kefu.WxMpKefuMessage;
import me.chanjar.weixin.mp.builder.kefu.ImageBuilder;
import me.chanjar.weixin.mp.builder.kefu.MiniProgramPageBuilder;
import me.chanjar.weixin.mp.builder.kefu.MpNewsBuilder;
import me.chanjar.weixin.mp.builder.kefu.MusicBuilder;
import me.chanjar.weixin.mp.builder.kefu.NewsBuilder;
import me.chanjar.weixin.mp.builder.kefu.TextBuilder;
import me.chanjar.weixin.mp.builder.kefu.VideoBuilder;
import me.chanjar.weixin.mp.builder.kefu.VoiceBuilder;
import me.chanjar.weixin.mp.builder.kefu.WxCardBuilder;
import me.chanjar.weixin.mp.builder.kefu.WxMsgMenuBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class MsgReplyServiceImpl implements MsgReplyService {
   private static final Logger log = LoggerFactory.getLogger(MsgReplyServiceImpl.class);
   @Autowired
   MsgReplyRuleService msgReplyRuleService;
   @Autowired
   WxMpService wxMpService;
   @Value("${wx.mp.autoReplyInterval:1000}")
   Long autoReplyInterval;
   @Autowired
   WxMsgService wxMsgService;

   public boolean tryAutoReply(String appid, boolean exactMatch, String toUser, String keywords) {
      try {
         List<MsgReplyRule> rules = this.msgReplyRuleService.getMatchedRules(appid, exactMatch, keywords);
         if (rules.isEmpty()) {
            return false;
         } else {
            for (MsgReplyRule rule : rules) {
               if (!isSupportedReplyType(rule.getReplyType())) {
                  throw new IllegalArgumentException("不支持的回复类型: " + rule.getReplyType());
               }
            }
            long delay = 0L;

            for(Iterator var8 = rules.iterator(); var8.hasNext(); delay += this.autoReplyInterval) {
               MsgReplyRule rule = (MsgReplyRule)var8.next();
               TaskExcutor.schedule(() -> {
                  if (!this.wxMpService.switchover(appid)) {
                     log.error("自动回复失败，公众号配置不存在: appid={}", appid);
                     return;
                  }
                  this.reply(toUser, rule.getReplyType(), rule.getReplyContent());
               }, delay, TimeUnit.MILLISECONDS);
            }

            return true;
         }
      } catch (Exception var10) {
         log.error("自动回复出错：", var10);
         return false;
      }
   }

   public void replyText(String toUser, String content) throws WxErrorException {
      this.wxMpService.getKefuService().sendKefuMessage(((TextBuilder)WxMpKefuMessage.TEXT().toUser(toUser)).content(content).build());
      JSONObject json = (new JSONObject()).fluentPut("content", content);
      this.wxMsgService.addWxMsg(WxMsg.buildOutMsg("text", toUser, json));
   }

   public void replyImage(String toUser, String mediaId) throws WxErrorException {
      this.wxMpService.getKefuService().sendKefuMessage(((ImageBuilder)WxMpKefuMessage.IMAGE().toUser(toUser)).mediaId(mediaId).build());
      JSONObject json = (new JSONObject()).fluentPut("mediaId", mediaId);
      this.wxMsgService.addWxMsg(WxMsg.buildOutMsg("image", toUser, json));
   }

   public void replyVoice(String toUser, String mediaId) throws WxErrorException {
      this.wxMpService.getKefuService().sendKefuMessage(((VoiceBuilder)WxMpKefuMessage.VOICE().toUser(toUser)).mediaId(mediaId).build());
      JSONObject json = (new JSONObject()).fluentPut("mediaId", mediaId);
      this.wxMsgService.addWxMsg(WxMsg.buildOutMsg("voice", toUser, json));
   }

   public void replyVideo(String toUser, String mediaId) throws WxErrorException {
      this.wxMpService.getKefuService().sendKefuMessage(((VideoBuilder)WxMpKefuMessage.VIDEO().toUser(toUser)).mediaId(mediaId).build());
      JSONObject json = (new JSONObject()).fluentPut("mediaId", mediaId);
      this.wxMsgService.addWxMsg(WxMsg.buildOutMsg("video", toUser, json));
   }

   public void replyMusic(String toUser, String musicInfoJson) throws WxErrorException {
      JSONObject json = JSON.parseObject(musicInfoJson);
      this.wxMpService.getKefuService().sendKefuMessage(((MusicBuilder)WxMpKefuMessage.MUSIC().toUser(toUser)).musicUrl(json.getString("musicurl")).hqMusicUrl(json.getString("hqmusicurl")).title(json.getString("title")).description(json.getString("description")).thumbMediaId(json.getString("thumb_media_id")).build());
      this.wxMsgService.addWxMsg(WxMsg.buildOutMsg("music", toUser, json));
   }

   public void replyNews(String toUser, String newsInfoJson) throws WxErrorException {
      final WxMpKefuMessage.WxArticle wxArticle = (WxMpKefuMessage.WxArticle)JSON.parseObject(newsInfoJson, WxMpKefuMessage.WxArticle.class);
      List<WxMpKefuMessage.WxArticle> newsList = new ArrayList<WxMpKefuMessage.WxArticle>() {
         {
            this.add(wxArticle);
         }
      };
      this.wxMpService.getKefuService().sendKefuMessage(((NewsBuilder)WxMpKefuMessage.NEWS().toUser(toUser)).articles(newsList).build());
      this.wxMsgService.addWxMsg(WxMsg.buildOutMsg("news", toUser, JSON.parseObject(newsInfoJson)));
   }

   public void replyMpNews(String toUser, String mediaId) throws WxErrorException {
      this.wxMpService.getKefuService().sendKefuMessage(((MpNewsBuilder)WxMpKefuMessage.MPNEWS().toUser(toUser)).mediaId(mediaId).build());
      JSONObject json = (new JSONObject()).fluentPut("mediaId", mediaId);
      this.wxMsgService.addWxMsg(WxMsg.buildOutMsg("mpnews", toUser, json));
   }

   public void replyWxCard(String toUser, String cardId) throws WxErrorException {
      this.wxMpService.getKefuService().sendKefuMessage(((WxCardBuilder)WxMpKefuMessage.WXCARD().toUser(toUser)).cardId(cardId).build());
      JSONObject json = (new JSONObject()).fluentPut("cardId", cardId);
      this.wxMsgService.addWxMsg(WxMsg.buildOutMsg("wxcard", toUser, json));
   }

   public void replyMiniProgram(String toUser, String miniProgramInfoJson) throws WxErrorException {
      JSONObject json = JSON.parseObject(miniProgramInfoJson);
      this.wxMpService.getKefuService().sendKefuMessage(((MiniProgramPageBuilder)WxMpKefuMessage.MINIPROGRAMPAGE().toUser(toUser)).title(json.getString("title")).appId(json.getString("appid")).pagePath(json.getString("pagepath")).thumbMediaId(json.getString("thumb_media_id")).build());
      this.wxMsgService.addWxMsg(WxMsg.buildOutMsg("miniprogram", toUser, json));
   }

   public void replyMsgMenu(String toUser, String msgMenusJson) throws WxErrorException {
      JSONObject json = JSON.parseObject(msgMenusJson);
      List<WxMpKefuMessage.MsgMenu> msgMenus = JSON.parseArray(json.getString("list"), WxMpKefuMessage.MsgMenu.class);
      this.wxMpService.getKefuService().sendKefuMessage(((WxMsgMenuBuilder)WxMpKefuMessage.MSGMENU().toUser(toUser)).headContent(json.getString("head_content")).tailContent(json.getString("tail_content")).msgMenus(msgMenus).build());
      this.wxMsgService.addWxMsg(WxMsg.buildOutMsg("msgmenu", toUser, json));
   }
}
