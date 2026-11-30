package com.bixww.weixin.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.weixin.model.WxAccount;
import com.bixww.xcommon.vo.IPage;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.util.StringUtils;

@Mapper
public interface WxAccountMapper extends BaseMapper<WxAccount> {
   default IPage<WxAccount> list(IPage<WxAccount> page, String name) {
      QueryWrapper<WxAccount> queryWrapper = (QueryWrapper)(new QueryWrapper()).like(StringUtils.hasText(name), "name", name);
      return (IPage)this.selectPage(page, queryWrapper);
   }
}
