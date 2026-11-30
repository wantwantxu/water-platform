package com.bixww.weixin.controller;

import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import me.chanjar.weixin.common.bean.menu.WxMenu;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.menu.WxMpMenu;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/wxadmin/menu"})
@Api(
   tags = {"公众号菜单-管理后台"}
)
public class WxMenuController {
   Logger logger = LoggerFactory.getLogger(this.getClass());
   private final WxMpService wxService;
   @Autowired
   private WxMpService wxMpService;
   @Value("${wx.mp.configs[0].appId}")
   private String appid;

   @GetMapping({"/getMenu"})
   @ApiOperation("获取公众号菜单")
   public CommonResult<WxMpMenu> getMenu() throws WxErrorException {
      this.wxMpService.switchoverTo(this.appid);
      WxMpMenu wxMpMenu = this.wxService.getMenuService().menuGet();
      return CommonResult.success(wxMpMenu);
   }

   @PostMapping({"/updateMenu"})
   @ApiOperation("创建、更新菜单")
   public CommonResult<WxMenu> updateMenu(@RequestBody WxMenu wxMenu) throws WxErrorException {
      this.wxMpService.switchoverTo(this.appid);
      this.wxService.getMenuService().menuCreate(wxMenu);
      return CommonResult.success(wxMenu);
   }

   public WxMenuController(WxMpService wxService) {
      this.wxService = wxService;
   }
}
