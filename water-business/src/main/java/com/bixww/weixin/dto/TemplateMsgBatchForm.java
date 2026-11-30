package com.bixww.weixin.dto;

import java.util.List;
import java.util.Map;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import lombok.Data;
import me.chanjar.weixin.mp.bean.template.WxMpTemplateData;
import me.chanjar.weixin.mp.bean.template.WxMpTemplateMessage;

@Data
public class TemplateMsgBatchForm {
   @NotNull(
   message = "需用户筛选条件参数"
) Map<String, Object> wxUserFilterParams;
   private @NotEmpty(
   message = "模板ID不得为空"
) String templateId;
   private String url;
   private WxMpTemplateMessage.MiniProgram miniprogram;
   private @NotEmpty(
   message = "消息模板数据不得为空"
) List<WxMpTemplateData> data;
}
