package com.bixww.weixin.dto;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Size;

@Data
public class WxQrCodeForm {
   private @NotEmpty(
   message = "场景值ID不得为空"
) @Size(
   min = 1,
   max = 64,
   message = "场景值长度限制为1到64"
) String sceneStr;
   private @Max(
   value = 2592000L,
   message = "过期时间不得超过30天"
) Integer expireSeconds;
   private Boolean isTemp = true;
}
