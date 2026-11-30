package com.bixww.weixin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bixww.weixin.model.MsgTemplate;
import com.bixww.weixin.query.MsgTemplateQuery;
import com.bixww.xcommon.vo.IPage;
import com.bixww.xcommon.vo.Page;
import me.chanjar.weixin.common.error.WxErrorException;

public interface MsgTemplateService extends IService<MsgTemplate> {
   IPage<MsgTemplate> queryPage(Page<MsgTemplate> var1, MsgTemplateQuery var2);

   MsgTemplate selectByName(String var1);

   void syncWxTemplate(String var1) throws WxErrorException;
}
