package com.bixww.weixin.dto;

import java.util.Arrays;
import javax.validation.constraints.NotNull;

import lombok.Data;
import org.hibernate.validator.constraints.Length;

@Data
public class WxUserBatchTaggingForm {
   private @NotNull(
   message = "标签ID不得为空"
) Long tagid;
   private @NotNull(
   message = "openid列表不得为空"
) @Length(
   min = 1,
   max = 50,
   message = "每次处理数量1-50个"
) String[] openidList;
}
