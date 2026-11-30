package com.bixww.weixin.dto;

import lombok.Data;

import javax.validation.constraints.NotEmpty;

@Data
public class WxMsgReplyForm {
   private @NotEmpty(
   message = "用户信息不得为空"
) String openid;
   private @NotEmpty(
   message = "回复类型不得为空"
) String replyType;
   private @NotEmpty(
   message = "回复内容不得为空"
) String replyContent;
}
