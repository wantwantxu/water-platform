package com.bixww.weixin.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.weixin.model.WxFans;
import com.bixww.weixin.query.WxFansQuery;
import com.bixww.xcommon.util.StringUtils;
import com.bixww.xcommon.vo.IPage;
import com.bixww.xcommon.vo.Page;

public interface WxFansMapper extends BaseMapper<WxFans> {
   default IPage<WxFans> list(Page<WxFans> page, WxFansQuery query) {
      String openid = query.getOpenid();
      String nickname = query.getName();
      String appid = query.getAppid();
      String city = query.getCity();
      String name = query.getName();
      String mobile = query.getMobile();
      String status = query.getStatus();
      QueryWrapper<WxFans> queryWrapperX = (QueryWrapper)((QueryWrapper)((QueryWrapper)((QueryWrapper)((QueryWrapper)((QueryWrapper)((QueryWrapper)((QueryWrapper)(new QueryWrapper()).like(StringUtils.isNotBlank(name), "name", name)).eq(StringUtils.isNotBlank(mobile), "mobile", mobile)).eq(StringUtils.isNotBlank(status), "status", status)).eq(StringUtils.isNotBlank(appid), "appid", appid)).eq(StringUtils.isNotBlank(openid), "openid", openid)).like(StringUtils.isNotBlank(nickname), "nickname", nickname)).eq(StringUtils.isNotBlank(city), "city", city)).orderByDesc("subscribe_time");
      return (IPage)this.selectPage(page, queryWrapperX);
   }
}
