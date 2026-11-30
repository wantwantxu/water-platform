package com.bixww.weixin.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.weixin.model.WxQrCode;
import com.bixww.weixin.query.WxQrCodeQuery;
import com.bixww.xcommon.vo.IPage;
import org.apache.ibatis.annotations.CacheNamespace;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.util.StringUtils;

@Mapper
@CacheNamespace(
   flushInterval = 300000L
)
public interface WxQrCodeMapper extends BaseMapper<WxQrCode> {
   default IPage<WxQrCode> list(IPage<WxQrCode> page, WxQrCodeQuery query) {
      String sceneStr = query.getSceneStr();
      String appid = query.getAppid();
      QueryWrapper<WxQrCode> queryWrapper = (QueryWrapper)((QueryWrapper)(new QueryWrapper()).eq(StringUtils.hasText(appid), "appid", appid)).like(StringUtils.hasText(sceneStr), "scene_str", sceneStr);
      return (IPage)this.selectPage(page, queryWrapper);
   }
}
