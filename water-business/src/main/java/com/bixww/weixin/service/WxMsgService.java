package com.bixww.weixin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bixww.weixin.model.WxMsg;
import com.bixww.weixin.query.WxMsgQuery;
import com.bixww.xcommon.vo.IPage;

public interface WxMsgService extends IService<WxMsg> {
   IPage<WxMsg> queryPage(IPage<WxMsg> var1, WxMsgQuery var2);

   void addWxMsg(WxMsg var1);
}
