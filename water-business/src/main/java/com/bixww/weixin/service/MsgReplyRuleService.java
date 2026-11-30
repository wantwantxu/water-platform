package com.bixww.weixin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bixww.weixin.model.MsgReplyRule;
import com.bixww.weixin.query.MsgReplyRuleQuery;
import com.bixww.xcommon.vo.IPage;
import com.bixww.xcommon.vo.Page;
import java.util.List;

public interface MsgReplyRuleService extends IService<MsgReplyRule> {
   IPage<MsgReplyRule> queryPage(Page<MsgReplyRule> var1, MsgReplyRuleQuery var2);

   boolean save(MsgReplyRule var1);

   List<MsgReplyRule> getRules();

   List<MsgReplyRule> getValidRules();

   List<MsgReplyRule> getMatchedRules(String var1, boolean var2, String var3);
}
