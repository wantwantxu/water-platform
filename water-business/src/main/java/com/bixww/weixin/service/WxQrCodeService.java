package com.bixww.weixin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bixww.weixin.dto.WxQrCodeForm;
import com.bixww.weixin.model.WxQrCode;
import com.bixww.weixin.query.WxQrCodeQuery;
import com.bixww.xcommon.vo.IPage;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.bean.result.WxMpQrCodeTicket;

public interface WxQrCodeService extends IService<WxQrCode> {
   IPage<WxQrCode> queryPage(IPage<WxQrCode> var1, WxQrCodeQuery var2);

   WxMpQrCodeTicket createQrCode(String var1, WxQrCodeForm var2) throws WxErrorException;
}
