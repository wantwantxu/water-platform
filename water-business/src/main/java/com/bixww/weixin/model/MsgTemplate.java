package com.bixww.weixin.model;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;

import lombok.Data;
import me.chanjar.weixin.mp.bean.template.WxMpTemplate;

@Data
@TableName("ss_wx_msg_template")
public class MsgTemplate implements Serializable {
   private static final long serialVersionUID = 1L;
   @TableId(
      type = IdType.AUTO
   )
   private Long id;
   private String appid;
   private String templateId;
   private String name;
   private String title;
   private String content;
   private JSONArray data;
   private String url;
   private JSONObject miniprogram;
   private String status;
   private Date updateTime;

   public MsgTemplate() {
   }

   public MsgTemplate(WxMpTemplate mpTemplate, String appid) {
      this.appid = appid;
      this.templateId = mpTemplate.getTemplateId();
      this.title = mpTemplate.getTitle();
      this.name = mpTemplate.getTemplateId();
      this.content = mpTemplate.getContent();
      this.status = "true";
      this.updateTime = new Date();
   }
}
