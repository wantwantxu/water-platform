package com.bixww.weixin.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.weixin.model.MsgReplyRule;
import com.bixww.weixin.query.MsgReplyRuleQuery;
import com.bixww.xcommon.vo.IPage;
import com.bixww.xcommon.vo.Page;
import org.springframework.util.StringUtils;

public interface MsgReplyRuleMapper extends BaseMapper<MsgReplyRule> {
   default IPage<MsgReplyRule> list(Page<MsgReplyRule> page, MsgReplyRuleQuery query) {
      String matchValue = query.getMatchValue();
      String appid = query.getAppid();
      QueryWrapper<MsgReplyRule> queryWrapper = new QueryWrapper<>();
      if (StringUtils.hasText(appid)) {
         queryWrapper.and(w -> w.eq("appid", appid).or().apply("appid is null or appid = ''"));
      } else {
         queryWrapper.apply("appid is null or appid = ''");
      }
      if (StringUtils.hasText(matchValue)) {
         queryWrapper.like("match_value", matchValue);
      }
      queryWrapper.orderByDesc("update_time");
      return (IPage)this.selectPage(page, queryWrapper);
   }
}
