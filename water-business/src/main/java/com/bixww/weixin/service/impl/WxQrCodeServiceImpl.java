package com.bixww.weixin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bixww.weixin.dto.WxQrCodeForm;
import com.bixww.weixin.mapper.WxQrCodeMapper;
import com.bixww.weixin.model.WxQrCode;
import com.bixww.weixin.query.WxQrCodeQuery;
import com.bixww.weixin.service.WxQrCodeService;
import com.bixww.xcommon.vo.IPage;
import java.util.Date;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.result.WxMpQrCodeTicket;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service("wxQrCodeService")
public class WxQrCodeServiceImpl extends ServiceImpl<WxQrCodeMapper, WxQrCode> implements WxQrCodeService {
   private final WxMpService wxService;
   @Autowired
   private WxQrCodeMapper mapper;

   public IPage<WxQrCode> queryPage(IPage<WxQrCode> page, WxQrCodeQuery query) {
      return this.mapper.list(page, query);
   }

   public WxMpQrCodeTicket createQrCode(String appid, WxQrCodeForm form) throws WxErrorException {
      WxMpQrCodeTicket ticket;
      if (form.getIsTemp()) {
         ticket = this.wxService.getQrcodeService().qrCodeCreateTmpTicket(form.getSceneStr(), form.getExpireSeconds());
      } else {
         ticket = this.wxService.getQrcodeService().qrCodeCreateLastTicket(form.getSceneStr());
      }

      WxQrCode wxQrCode = new WxQrCode(form, appid);
      wxQrCode.setTicket(ticket.getTicket());
      wxQrCode.setUrl(ticket.getUrl());
      if (form.getIsTemp()) {
         wxQrCode.setExpireTime(new Date(System.currentTimeMillis() + (long)ticket.getExpireSeconds() * 1000L));
      }

      this.save(wxQrCode);
      return ticket;
   }

   public WxQrCodeServiceImpl(WxMpService wxService) {
      this.wxService = wxService;
   }
}
