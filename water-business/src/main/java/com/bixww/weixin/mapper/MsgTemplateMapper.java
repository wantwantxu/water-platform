package com.bixww.weixin.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.weixin.model.MsgTemplate;
import com.bixww.weixin.query.MsgTemplateQuery;
import com.bixww.xcommon.vo.IPage;
import com.bixww.xcommon.vo.Page;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.util.StringUtils;

@Mapper
public interface MsgTemplateMapper extends BaseMapper<MsgTemplate> {
   default IPage<MsgTemplate> list(Page<MsgTemplate> page, MsgTemplateQuery msgTemplateQuery) {
      String title = msgTemplateQuery.getTitle();
      String name = msgTemplateQuery.getName();
      String appid = msgTemplateQuery.getAppid();
      QueryWrapper<MsgTemplate> queryWrapper = (QueryWrapper)((QueryWrapper)((QueryWrapper)((QueryWrapper)(new QueryWrapper()).eq(StringUtils.hasText(appid), "appid", appid)).like(StringUtils.hasText(title), "title", title)).like(StringUtils.hasText(name), "name", name)).orderByDesc("update_time");
      return (IPage)this.selectPage(page, queryWrapper);
   }
}
