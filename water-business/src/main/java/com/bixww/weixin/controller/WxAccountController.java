package com.bixww.weixin.controller;

import com.bixww.weixin.model.WxAccount;
import com.bixww.weixin.service.WxAccountService;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/wxadmin/account"})
@Api(
   tags = {"公众号账号-管理后台"}
)
public class WxAccountController {
   @Autowired
   private WxAccountService wxAccountService;

   @GetMapping({"/list"})
   @ApiOperation("列表")
   public CommonResult<List<WxAccount>> list() {
      List<WxAccount> list = this.wxAccountService.list();
      List<WxAccount> masked = new ArrayList<>(list.size());
      for (WxAccount account : list) {
         masked.add(mask(account));
      }
      return CommonResult.success(masked);
   }

   @GetMapping({"/info/{appid}"})
   @ApiOperation("详情")
   public CommonResult<WxAccount> info(@PathVariable("appid") String appid) {
      WxAccount wxAccount = (WxAccount)this.wxAccountService.getById(appid);
      return CommonResult.success(mask(wxAccount));
   }

   @PostMapping({"/save"})
   @ApiOperation("保存")
   public CommonResult<WxAccount> save(@RequestBody WxAccount wxAccount) {
      this.wxAccountService.save(wxAccount);
      return CommonResult.success(mask(wxAccount));
   }

   @PostMapping({"/delete"})
   @ApiOperation("删除")
   public CommonResult<String[]> delete(@RequestBody String[] appids) {
      this.wxAccountService.batchRemoveByIds(Arrays.asList(appids));
      return CommonResult.success(appids);
   }

   private WxAccount mask(WxAccount account) {
      if (account == null) {
         return null;
      }
      WxAccount masked = new WxAccount();
      masked.setAppid(account.getAppid());
      masked.setName(account.getName());
      masked.setType(account.getType());
      masked.setVerified(account.isVerified());
      masked.setSecret(account.getSecret() == null || account.getSecret().isEmpty() ? "" : "******");
      masked.setToken(account.getToken() == null || account.getToken().isEmpty() ? "" : "******");
      masked.setAesKey(account.getAesKey() == null || account.getAesKey().isEmpty() ? "" : "******");
      return masked;
   }
}
