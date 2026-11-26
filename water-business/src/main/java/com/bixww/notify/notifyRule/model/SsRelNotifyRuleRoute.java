package com.bixww.notify.notifyRule.model;

import com.baomidou.mybatisplus.annotation.IdType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableId;

import java.io.Serializable;

/**
 * 通知路径表;
 *
 * @date : 2025-6-6
 */
@ApiModel(value = "通知路径表", description = "")
@TableName("ss_rel_notifyRule_route")
public class SsRelNotifyRuleRoute implements Serializable, Cloneable {
    /**
     * ID
     */
    @ApiModelProperty(name = "ID", notes = "")
    @TableId(type = IdType.AUTO)
    private Integer id;
    /**
     * 通知规则ID
     */
    @ApiModelProperty(name = "通知规则ID", notes = "")
    private Integer notifyRuleId;
    /**
     * 标签ID
     */
    @ApiModelProperty(name = "标签ID", notes = "")
    private Integer personnelTagId;
    /**
     * 通知方式
     */
    @ApiModelProperty(name = "通知方式", notes = "")
    private String notifyMethod;
    /**
     * 通知级别
     */
    @ApiModelProperty(name = "通知级别", notes = "")
    private Integer level;

    /** 
     * INTERNAL  内部通知
     * EXTERNAL  外部通知
     * ALL       全部
     */
    private String targetType;

    /**
     * 升级等待时间（分钟）：当前级别发出后，未确认则等待该时间再发下一级
     */
    @ApiModelProperty(name = "升级等待分钟", notes = "")
    private Integer escalationMinutes;

    /**
     * ID
     */
    public Integer getId() {
        return this.id;
    }

    /**
     * ID
     */
    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getNotifyRuleId() {
        return notifyRuleId;
    }

    public void setNotifyRuleId(Integer notifyRuleId) {
        this.notifyRuleId = notifyRuleId;
    }

    /**
     * 标签ID
     */
    public Integer getPersonnelTagId() {
        return this.personnelTagId;
    }

    /**
     * 标签ID
     */
    public void setPersonnelTagId(Integer personnelTagId) {
        this.personnelTagId = personnelTagId;
    }

    /**
     * 通知方式
     */
    public String getNotifyMethod() {
        return this.notifyMethod;
    }

    /**
     * 通知方式
     */
    public void setNotifyMethod(String notifyMethod) {
        this.notifyMethod = notifyMethod;
    }

    public Integer getLevel() {
        return level;
    }

    public void setLevel(Integer level) {
        this.level = level;
    }

    public String getTargetType() {
        return targetType;
    }

    public void setTargetType(String targetType) {
        this.targetType = targetType;
    }

    public Integer getEscalationMinutes() {
        return escalationMinutes;
    }

    public void setEscalationMinutes(Integer escalationMinutes) {
        this.escalationMinutes = escalationMinutes;
    }
}