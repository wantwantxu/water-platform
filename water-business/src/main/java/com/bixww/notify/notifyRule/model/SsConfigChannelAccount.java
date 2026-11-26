package com.bixww.notify.notifyRule.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

/**
 * 渠道账号配置（钉钉群webhook / 企业微信群webhook / 邮箱地址）。
 * <p>
 * 通知规则选了 DINGDING / WECHAT_WORK / EMAIL 渠道时，
 * 向所有该类型且 status=启用 的账号 targetAddress 群发。
 * </p>
 */
@TableName("ss_config_channel_account")
public class SsConfigChannelAccount {
    @TableId(type = IdType.AUTO)
    private Integer id;

    /** 渠道类型：DINGDING / WECHAT_WORK / EMAIL */
    private String channelType;

    /** 账号名称（如"防汛钉钉群"） */
    private String name;

    /** 目标地址：钉钉/企业微信的 webhook URL，或邮箱地址 */
    private String targetAddress;

    /** 钉钉加签密钥（开启加签安全设置时填，可空） */
    private String secret;

    /**
     * 钉钉自定义关键词（开启「自定义关键词」安全设置时填，可空）。
     * 发送时若正文未包含该词，会自动前置拼入。
     */
    private String keyword;

    /** 启用状态：1=启用，0=禁用 */
    private Integer status;

    /** 备注 */
    private String comments;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getChannelType() {
        return channelType;
    }

    public void setChannelType(String channelType) {
        this.channelType = channelType;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTargetAddress() {
        return targetAddress;
    }

    public void setTargetAddress(String targetAddress) {
        this.targetAddress = targetAddress;
    }

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }
}
