package com.bixww.weixin.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.sql.Time;
import java.util.Date;
import javax.validation.constraints.NotEmpty;

@Data
@TableName("ss_wx_msg_reply_rule")
public class MsgReplyRule implements Serializable {
   private static final long serialVersionUID = 1L;
   @TableId(
      type = IdType.AUTO
   )
   private Long ruleId;
   private String appid;
   private @NotEmpty(
   message = "规则名称不得为空"
) String ruleName;
   private @NotEmpty(
   message = "匹配关键词不得为空"
) String matchValue;
   private boolean exactMatch;
   private String replyType;
   private @NotEmpty(
   message = "回复内容不得为空"
) String replyContent;
   private boolean status;
   private String desc;
   private Time effectTimeStart;
   private Time effectTimeEnd;
   private int priority;
   private Date updateTime;
}
