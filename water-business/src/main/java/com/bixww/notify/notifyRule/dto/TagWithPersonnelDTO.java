package com.bixww.notify.notifyRule.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * 标签 + 其下人员的树型结构 DTO。
 * <p>
 * 一级是标签，children 为该标签下的人员列表。同一人员可同时出现在多个标签下。
 * </p>
 */
public class TagWithPersonnelDTO {
    private Integer tagId;
    private String tagName;
    private String comments;
    private Boolean systemFlag;

    /** 该标签下的人员列表 */
    private List<PersonnelNode> children = new ArrayList<>();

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

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public Boolean getSystemFlag() {
        return systemFlag;
    }

    public void setSystemFlag(Boolean systemFlag) {
        this.systemFlag = systemFlag;
    }

    public List<PersonnelNode> getChildren() {
        return children;
    }

    public void setChildren(List<PersonnelNode> children) {
        this.children = children;
    }

    /**
     * 标签下的人员节点（只含人员真实存在的字段）。
     */
    public static class PersonnelNode {
        private Integer id;
        private String fullName;
        private String tel;
        private String wechatId;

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

        public String getWechatId() {
            return wechatId;
        }

        public void setWechatId(String wechatId) {
            this.wechatId = wechatId;
        }
    }
}
