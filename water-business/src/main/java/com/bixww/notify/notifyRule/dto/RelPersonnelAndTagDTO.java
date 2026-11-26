package com.bixww.notify.notifyRule.dto;


import java.util.ArrayList;
import java.util.List;

public class RelPersonnelAndTagDTO {
    private Integer id;
    private String fullName;
    private String tel;
    private String email;
    private String wechatId;    // 微信OpenID（公众号）
    private String wechatworkId;     // 企业微信UserID
    private String dingtalkId;  // 钉钉UserID
    private List<Integer> tagIdList = new ArrayList<>();
    private List<String> tagNameList = new ArrayList<>();
    private String tagIds;   // tagIdList 拼接为字符串
    private String tagNames; // tagNameList 拼接为字符串

    // 单条结果中的一条标签
    private Integer tagId;
    private String tagName;
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getTel() {
        return tel;
    }

    public void setTel(String tel) {
        this.tel = tel;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getWechatId() {
        return wechatId;
    }

    public void setWechatId(String wechatId) {
        this.wechatId = wechatId;
    }

    public String getWechatworkId() {
        return wechatworkId;
    }

    public void setWechatworkId(String wechatworkId) {
        this.wechatworkId = wechatworkId;
    }

    public String getDingtalkId() {
        return dingtalkId;
    }

    public void setDingtalkId(String dingtalkId) {
        this.dingtalkId = dingtalkId;
    }

    public String getTagIds() {
        return tagIds;
    }

    public void setTagIds(String tagIds) {
        this.tagIds = tagIds;
    }

    public String getTagNames() {
        return tagNames;
    }

    public void setTagNames(String tagNames) {
        this.tagNames = tagNames;
    }

    public List<Integer> getTagIdList() {
        return tagIdList;
    }

    public void setTagIdList(List<Integer> tagIdList) {
        this.tagIdList = tagIdList;
    }

    public List<String> getTagNameList() {
        return tagNameList;
    }

    public void setTagNameList(List<String> tagNameList) {
        this.tagNameList = tagNameList;
    }

    public Integer getTagId() {
        return tagId;
    }

    public void setTagId(Integer tagId) {
        this.tagId = tagId;
    }

    public String getTagName() {
        return tagName;
    }

    public void setTagName(String tagName) {
        this.tagName = tagName;
    }
}