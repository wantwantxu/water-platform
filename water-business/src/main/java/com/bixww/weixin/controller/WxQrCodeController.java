package com.bixww.weixin.controller;

import com.bixww.weixin.dto.WxQrCodeForm;
import com.bixww.weixin.model.WxQrCode;
import com.bixww.weixin.query.WxQrCodeQuery;
import com.bixww.weixin.service.WxQrCodeService;
import com.bixww.common.vo.CommonResult;
import com.bixww.xcommon.vo.IPage;
import com.bixww.xcommon.vo.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.result.WxMpQrCodeTicket;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/wxadmin/qrCode"})
@Api(
   tags = {"公众号带参二维码-管理后台"}
)
public class WxQrCodeController {
   Logger logger = LoggerFactory.getLogger(this.getClass());
   @Autowired
   private WxQrCodeService wxQrCodeService;
   @Autowired
   private WxMpService wxMpService;

   @PostMapping({"/createTicket"})
   @ApiOperation(
      value = "创建带参二维码ticket",
      notes = "ticket可以换取二维码图片"
   )
   public CommonResult<WxMpQrCodeTicket> createTicket(@CookieValue String appid, @RequestBody WxQrCodeForm form) throws WxErrorException {
      this.wxMpService.switchoverTo(appid);
      WxMpQrCodeTicket ticket = this.wxQrCodeService.createQrCode(appid, form);
      return CommonResult.success(ticket);
   }

   @GetMapping({"/list"})
   @ApiOperation("列表")
   public CommonResult<IPage<WxQrCode>> list(@CookieValue String appid, Page<WxQrCode> page, WxQrCodeQuery query) {
      query.setAppid(appid);
      IPage<WxQrCode> list = this.wxQrCodeService.queryPage(page, query);
      return CommonResult.success(list);
   }

   @GetMapping({"/info/{id}"})
   @ApiOperation("详情")
   public CommonResult<WxQrCode> info(@CookieValue String appid, @PathVariable("id") Long id) {
      WxQrCode wxQrCode = (WxQrCode)this.wxQrCodeService.getById(id);
      if (wxQrCode == null || !appid.equals(wxQrCode.getAppid())) {
         return CommonResult.failed("二维码不存在或无权访问");
      }
      return CommonResult.success(wxQrCode);
   }

   @PostMapping({"/delete"})
   @ApiOperation("删除")
   public CommonResult<Long[]> delete(@CookieValue String appid, @RequestBody Long[] ids) {
      List<WxQrCode> records = this.wxQrCodeService.listByIds(Arrays.asList(ids));
      List<Long> allowedIds = records.stream()
              .filter(item -> appid.equals(item.getAppid()))
              .map(WxQrCode::getId)
              .collect(Collectors.toList());
      if (!allowedIds.isEmpty()) {
         this.wxQrCodeService.removeByIds(allowedIds);
      }
      return CommonResult.success(ids);
   }
}
