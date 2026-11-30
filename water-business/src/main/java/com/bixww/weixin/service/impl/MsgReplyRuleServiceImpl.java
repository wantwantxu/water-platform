package com.bixww.weixin.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bixww.weixin.mapper.MsgReplyRuleMapper;
import com.bixww.weixin.model.MsgReplyRule;
import com.bixww.weixin.query.MsgReplyRuleQuery;
import com.bixww.weixin.service.MsgReplyRuleService;
import com.bixww.xcommon.vo.IPage;
import com.bixww.xcommon.vo.Page;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class MsgReplyRuleServiceImpl extends ServiceImpl<MsgReplyRuleMapper, MsgReplyRule> implements MsgReplyRuleService {
   @Autowired
   MsgReplyRuleMapper msgReplyRuleMapper;

   public IPage<MsgReplyRule> queryPage(Page<MsgReplyRule> page, MsgReplyRuleQuery query) {
      return this.msgReplyRuleMapper.list(page, query);
   }

   public boolean save(MsgReplyRule msgReplyRule) {
      if (msgReplyRule.getRuleId() != null && msgReplyRule.getRuleId() > 0L) {
         return this.msgReplyRuleMapper.updateById(msgReplyRule) > 0;
      }
      return this.msgReplyRuleMapper.insert(msgReplyRule) > 0;
   }

   public List<MsgReplyRule> getRules() {
      return this.msgReplyRuleMapper.selectList((Wrapper)(new QueryWrapper()).orderByDesc("rule_id"));
   }

   public List<MsgReplyRule> getValidRules() {
      return this.msgReplyRuleMapper.selectList((Wrapper)((QueryWrapper)((QueryWrapper)((QueryWrapper)(new QueryWrapper()).eq("status", true)).isNotNull("match_value")).ne("match_value", "")).orderByDesc("priority"));
   }

   public List<MsgReplyRule> getMatchedRules(String appid, boolean exactMatch, String keywords) {
      LocalTime now = LocalTime.now();
      return (List)this.getValidRules().stream().filter((rule) -> {
         return !StringUtils.hasText(rule.getAppid()) || appid.equals(rule.getAppid());
      }).filter((rule) -> {
         return null == rule.getEffectTimeStart() || rule.getEffectTimeStart().toLocalTime().isBefore(now);
      }).filter((rule) -> {
         return null == rule.getEffectTimeEnd() || rule.getEffectTimeEnd().toLocalTime().isAfter(now);
      }).filter((rule) -> {
         return isMatch(exactMatch || rule.isExactMatch(), rule.getMatchValue().split(","), keywords);
      }).collect(Collectors.toList());
   }

   public static boolean isMatch(boolean exactMatch, String[] ruleWords, String checkWords) {
      if (!StringUtils.hasText(checkWords)) {
         return false;
      } else {
         String[] var3 = ruleWords;
         int var4 = ruleWords.length;

         for(int var5 = 0; var5 < var4; ++var5) {
            String words = var3[var5];
            if (exactMatch && words.equals(checkWords)) {
               return true;
            }

            if (!exactMatch && checkWords.contains(words)) {
               return true;
            }
         }

         return false;
      }
   }
}
