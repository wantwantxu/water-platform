package com.bixww.weixin.controller;

import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import me.chanjar.weixin.common.bean.menu.WxMenu;
import me.chanjar.weixin.common.bean.menu.WxMenuButton;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@Api(tags = "wx/config", description = "微信配置")
@RequestMapping(value = "/wx/config")
public class WxController {
    @Autowired
    private WxMpService wxService;
    @Value("${wx.mp.configs[0].appId}")
    private String appid;

    @ApiOperation("菜单配置")
    @RequestMapping(value = "/menu")
    @ResponseBody
    public CommonResult<String> menu() {
        WxMenu menu = new WxMenu();
        WxMenuButton button1 = new WxMenuButton();
        button1.setType("view");
        button1.setName("雨水情");
        button1.setUrl("http://dy.whssxxkj.com/#/");

        WxMenuButton button21 = new WxMenuButton();
        button21.setType("view");
        button21.setName("水情预警");
        button21.setUrl("http://dy.whssxxkj.com/#/?goto=/gzh/cms/articleList?categoryId=4&title=%E6%B0%B4%E6%83%85%E9%A2%84%E8%AD%A6");

        WxMenuButton button22 = new WxMenuButton();
        button22.setType("view");
        button22.setName("卫星云图");
        button22.setUrl("http://typhoon.nmc.cn/mobile.html");

        WxMenuButton button2 = new WxMenuButton();
        button2.setName("预报预警");
        button2.getSubButtons().add(button21);
        button2.getSubButtons().add(button22);

        WxMenuButton button31 = new WxMenuButton();
        button31.setType("view");
        button31.setName("四川水文");
        button31.setUrl("http://www.schwr.com/");

        WxMenuButton button32 = new WxMenuButton();
        button32.setType("view");
        button32.setName("通知公告");
        button32.setUrl("http://dy.whssxxkj.com/#/?goto=/gzh/cms/articleList?categoryId=1&title=%E9%80%9A%E7%9F%A5%E5%85%AC%E5%91%8A");

        WxMenuButton button33 = new WxMenuButton();
        button33.setType("view");
        button33.setName("水文科普");
        button33.setUrl("http://dy.whssxxkj.com/#/?goto=/gzh/cms/articleList?categoryId=2&title=%E6%B0%B4%E6%96%87%E7%A7%91%E6%99%AE");

        WxMenuButton button3 = new WxMenuButton();
        button3.setName("关于我们");
        button3.getSubButtons().add(button31);
        button3.getSubButtons().add(button32);
        button3.getSubButtons().add(button33);

        menu.getButtons().add(button1);
        menu.getButtons().add(button2);
        menu.getButtons().add(button3);
        String result = menu.toJson();

        try {
            wxService.switchoverTo(appid);
            wxService.getMenuService().menuCreate(menu);
            return CommonResult.success("设置成功！");
        } catch (WxErrorException e) {
            e.printStackTrace();
            return CommonResult.failed("设置失败: " + e.getMessage());
        }
    }
}
