package com.bixww.weixin.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import javax.validation.constraints.NotEmpty;

import lombok.Data;
import me.chanjar.weixin.mp.config.impl.WxMpDefaultConfigImpl;

@Data
@TableName("ss_wx_account")
public class WxAccount implements Serializable {
   private static final long serialVersionUID = 1L;
   @TableId(
      type = IdType.INPUT
   )
   private @NotEmpty(
   message = "appid不得为空"
) String appid;
   private @NotEmpty(
   message = "名称不得为空"
) String name;
   private int type;
   private boolean verified;
   private @NotEmpty(
   message = "appSecret不得为空"
) String secret;
   private String token;
   private String aesKey;

   public WxMpDefaultConfigImpl toWxMpConfigStorage() {
      WxMpDefaultConfigImpl configStorage = new WxMpDefaultConfigImpl();
      configStorage.setAppId(this.appid);
      configStorage.setSecret(this.secret);
      configStorage.setToken(this.token);
      configStorage.setAesKey(this.aesKey);
      return configStorage;
   }
}
