package com.bixww.weixin.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.weixin.model.WxMsg;
import com.bixww.weixin.query.WxMsgQuery;
import com.bixww.xcommon.vo.IPage;
import java.util.Arrays;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.util.StringUtils;

@Mapper
public interface WxMsgMapper extends BaseMapper<WxMsg> {
   default IPage<WxMsg> list(IPage<WxMsg> page, WxMsgQuery wxMsgQuery) {
      String msgTypes = wxMsgQuery.getMsgTypes();
      String startTime = wxMsgQuery.getStartTime();
      String openid = wxMsgQuery.getOpenid();
      String appid = wxMsgQuery.getAppid();
      QueryWrapper<WxMsg> queryWrapper = (QueryWrapper)((QueryWrapper)((QueryWrapper)((QueryWrapper)(new QueryWrapper()).eq(StringUtils.hasText(appid), "appid", appid)).in(StringUtils.hasText(msgTypes), "msg_type", Arrays.asList(msgTypes.split(",")))).eq(StringUtils.hasText(openid), "openid", openid)).ge(StringUtils.hasText(startTime), "create_time", startTime);
      return (IPage)this.selectPage(page, queryWrapper);
   }
}
