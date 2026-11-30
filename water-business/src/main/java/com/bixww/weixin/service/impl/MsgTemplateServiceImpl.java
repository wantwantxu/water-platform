package com.bixww.weixin.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bixww.weixin.mapper.MsgTemplateMapper;
import com.bixww.weixin.model.MsgTemplate;
import com.bixww.weixin.query.MsgTemplateQuery;
import com.bixww.weixin.service.MsgTemplateService;
import com.bixww.xcommon.vo.IPage;
import com.bixww.xcommon.vo.Page;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.template.WxMpTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

@Service("msgTemplateService")
public class MsgTemplateServiceImpl extends ServiceImpl<MsgTemplateMapper, MsgTemplate> implements MsgTemplateService {
   @Autowired
   private WxMpService wxService;
   @Autowired
   private MsgTemplateMapper msgTemplateMapper;

   public IPage<MsgTemplate> queryPage(Page<MsgTemplate> page, MsgTemplateQuery query) {
      return this.msgTemplateMapper.list(page, query);
   }

   public MsgTemplate selectByName(String name) {
      Assert.hasText(name, "模板名称不得为空");
      return (MsgTemplate)this.getOne((Wrapper)((QueryWrapper)((QueryWrapper)(new QueryWrapper()).eq("name", name)).in("status", "true", "1")).last("LIMIT 1"));
   }

   public void syncWxTemplate(String appid) throws WxErrorException {
      Assert.hasText(appid, "公众号appid不得为空");
      this.wxService.switchoverTo(appid);
      List<WxMpTemplate> wxMpTemplateList = this.wxService.getTemplateMsgService().getAllPrivateTemplate();
      List<MsgTemplate> templates = (List)wxMpTemplateList.stream().map((item) -> {
         return new MsgTemplate(item, appid);
      }).collect(Collectors.toList());
      Iterator var4 = templates.iterator();

      while(var4.hasNext()) {
         MsgTemplate template = (MsgTemplate)var4.next();
         MsgTemplate existing = this.msgTemplateMapper.selectOne(new QueryWrapper<MsgTemplate>()
                 .eq("appid", appid)
                 .eq("template_id", template.getTemplateId())
                 .last("LIMIT 1"));
         if (existing == null) {
            this.save(template);
         } else {
            template.setId(existing.getId());
            this.msgTemplateMapper.updateById(template);
         }
      }

   }
}
