package com.bixww.ss.dto;

import com.bixww.xcommon.annotation.TreeElement;

import java.util.ArrayList;
import java.util.List;

public class SsRuleActDto {
    @TreeElement(name="id")
    private String id;
    private String stcd;
    private String stnm;
    @TreeElement(name="pid")
    private String pid;
    private String type;
    private String opt;
    private String triggerId;

    private Integer priority;

    @TreeElement(name="children")
    private List<SsRuleActDto> children = new ArrayList<>();

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getStcd() {
        return stcd;
    }

    public void setStcd(String stcd) {
        this.stcd = stcd;
    }

    public String getStnm() {
        return stnm;
    }

    public void setStnm(String stnm) {
        this.stnm = stnm;
    }

    public String getPid() {
        return pid;
    }

    public void setPid(String pid) {
        this.pid = pid;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getOpt() {
        return opt;
    }

    public void setOpt(String opt) {
        this.opt = opt;
    }

    public String getTriggerId() {
        return triggerId;
    }

    public void setTriggerId(String triggerId) {
        this.triggerId = triggerId;
    }

    public Integer getPriority() {
        return priority;
    }

    public void setPriority(Integer priority) {
        this.priority = priority;
    }

    public List<SsRuleActDto> getChildren() {
        return children;
    }

    public void setChildren(List<SsRuleActDto> children) {
        this.children = children;
    }
}
