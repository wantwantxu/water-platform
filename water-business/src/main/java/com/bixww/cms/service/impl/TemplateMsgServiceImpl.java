package com.bixww.cms.service.impl;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.bixww.cms.service.TemplateMsgService;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.template.WxMpTemplateData;
import me.chanjar.weixin.mp.bean.template.WxMpTemplateMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TemplateMsgServiceImpl implements TemplateMsgService {

    private static final Logger log = LoggerFactory.getLogger(TemplateMsgServiceImpl.class);

    @Autowired
    private WxMpService wxMpService;

    @Value("${wx.mp.configs[0].appId}")
    private String appid;

    @Value("${wx.template.warn:}")
    private String warnTemplateId;

    @Value("${wx.server:}")
    private String server;

    @Override
    public void send(String json) {
        try {
            JSONObject jsonObject = JSONUtil.parseObj(json);
            String id = jsonObject.getStr("id");
            String title = jsonObject.getStr("title");
            String noticeType = jsonObject.getStr("noticeType");

            if (warnTemplateId == null || warnTemplateId.isEmpty()) {
                log.warn("模板ID未配置，跳过模板消息发送");
                return;
            }

            wxMpService.switchoverTo(appid);
            // 模板消息发送逻辑可在此扩展
            log.info("模板消息发送: id={}, title={}, noticeType={}", id, title, noticeType);
        } catch (Exception e) {
            log.error("模板消息发送失败", e);
        }
    }
}
