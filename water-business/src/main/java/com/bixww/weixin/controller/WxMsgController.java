package com.bixww.weixin.controller;

import com.bixww.weixin.dto.WxMsgReplyForm;
import com.bixww.weixin.model.WxMsg;
import com.bixww.weixin.query.WxMsgQuery;
import com.bixww.weixin.service.MsgReplyService;
import com.bixww.weixin.service.WxMsgService;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/wxadmin/msg"})
@Api(
   tags = {"公众号消息记录-管理后台"}
)
public class WxMsgController {
   @Autowired
   private WxMsgService wxMsgService;
   @Autowired
   private MsgReplyService msgReplyService;
   @Autowired
   private WxMpService wxMpService;
   @Value("${wx.mp.configs[0].appId}")
   private String appid;

   @GetMapping({"/list"})
   @ApiOperation("列表")
   public CommonResult<IPage<WxMsg>> list(Page<WxMsg> page, WxMsgQuery query) {
      query.setAppid(this.appid);
      IPage<WxMsg> list = this.wxMsgService.queryPage(page, query);
      return CommonResult.success(list);
   }

   @GetMapping({"/info/{id}"})
   @ApiOperation("详情")
   public CommonResult<WxMsg> info(@CookieValue String appid, @PathVariable("id") Long id) {
      WxMsg wxMsg = (WxMsg)this.wxMsgService.getById(id);
      if (wxMsg == null || !appid.equals(wxMsg.getAppid())) {
         return CommonResult.failed("消息不存在或无权访问");
      }
      return CommonResult.success(wxMsg);
   }

   @PostMapping({"/reply"})
   @ApiOperation("回复")
   public CommonResult<WxMsgReplyForm> reply(@CookieValue String appid, @RequestBody WxMsgReplyForm form) {
      if (form == null || form.getOpenid() == null || form.getOpenid().trim().isEmpty()
              || form.getReplyType() == null || form.getReplyType().trim().isEmpty()
              || form.getReplyContent() == null || form.getReplyContent().trim().isEmpty()) {
         return CommonResult.failed("回复参数不能为空");
      }
      try {
         this.wxMpService.switchoverTo(appid);
         this.msgReplyService.replyOrThrow(form.getOpenid(), form.getReplyType(), form.getReplyContent());
         return CommonResult.success(form);
      } catch (WxErrorException e) {
         return CommonResult.failed("回复失败: " + e.getMessage());
      } catch (IllegalArgumentException e) {
         return CommonResult.failed(e.getMessage());
      }
   }

   @PostMapping({"/delete"})
   @ApiOperation("删除")
   public CommonResult<Long[]> delete(@CookieValue String appid, @RequestBody Long[] ids) {
      List<WxMsg> records = this.wxMsgService.listByIds(Arrays.asList(ids));
      List<Long> allowedIds = records.stream()
              .filter(item -> appid.equals(item.getAppid()))
              .map(WxMsg::getId)
              .collect(Collectors.toList());
      if (!allowedIds.isEmpty()) {
         this.wxMsgService.removeByIds(allowedIds);
      }
      return CommonResult.success(ids);
   }
}
