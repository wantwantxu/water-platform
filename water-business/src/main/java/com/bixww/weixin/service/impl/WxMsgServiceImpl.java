package com.bixww.weixin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bixww.weixin.mapper.WxMsgMapper;
import com.bixww.weixin.model.WxMsg;
import com.bixww.weixin.query.WxMsgQuery;
import com.bixww.weixin.service.WxMsgService;
import com.bixww.xcommon.vo.IPage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service("wxMsgService")
public class WxMsgServiceImpl extends ServiceImpl<WxMsgMapper, WxMsg> implements WxMsgService {
   @Autowired
   private WxMsgMapper wxMsgMapper;

   public IPage<WxMsg> queryPage(IPage<WxMsg> page, WxMsgQuery wxMsgQuery) {
      return this.wxMsgMapper.list(page, wxMsgQuery);
   }

   @Async
   public void addWxMsg(WxMsg msg) {
      ((WxMsgMapper)this.baseMapper).insert(msg);
   }
}
