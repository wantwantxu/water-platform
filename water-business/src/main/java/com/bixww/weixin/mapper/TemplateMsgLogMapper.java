package com.bixww.weixin.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.weixin.model.TemplateMsgLog;
import com.bixww.xcommon.vo.IPage;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.util.StringUtils;

@Mapper
public interface TemplateMsgLogMapper extends BaseMapper<TemplateMsgLog> {
   default IPage<TemplateMsgLog> list(IPage<TemplateMsgLog> page, String appid) {
      QueryWrapper<TemplateMsgLog> queryWrapper = (QueryWrapper)(new QueryWrapper()).eq(StringUtils.hasText(appid), "appid", appid);
      return (IPage)this.selectPage(page, queryWrapper);
   }
}
