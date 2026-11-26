package com.bixww.notify.notifyRule.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableId;

import java.io.Serializable;
import java.sql.Time;

/**
 * 通知规则主表;
 *
 * @date : 2025-6-6
 */
@ApiModel(value = "通知规则主表", description = "")
@TableName("ss_config_notify_rule")
public class SsConfigNotifyRule implements Serializable, Cloneable {
    /**
     *
     */
    @ApiModelProperty(name = "", notes = "")
    @TableId(type = IdType.AUTO)
    private Integer id;
    /**
     * 规则名称
     */
    @ApiModelProperty(name = "规则名称", notes = "")
    private String ruleName;
    /**
     * 规则编码(系统标识用)
     */
    @ApiModelProperty(name = "规则编码(系统标识用)", notes = "")
    private String ruleCode;
    /**
     * 规则描述
     */
    @ApiModelProperty(name = "规则描述", notes = "")
    private String description;
    /**
     * 每天开始通知时间
     */
    @ApiModelProperty(name = "每天开始通知时间", notes = "")
    @TableField(value = "start_time")
    private Time startTime;
    /**
     * 每天结束通知时间
     */
    @ApiModelProperty(name = "每天结束通知时间", notes = "")
    @TableField(value = "end_time")
    private Time endTime;
    /**
     * 状态控制
     */
    @ApiModelProperty(name = "状态控制", notes = "")
    private String status;
    /** 通知对象分类 */
    private String targetType;
    /**
     * 重复报警统计时间窗口（分钟）
     */
    @ApiModelProperty(name = "重复报警时间窗口(分钟)", notes = "")
    private Integer repeatWindowMinutes;
    /**
     * 窗口内最大通知次数
     */
    @ApiModelProperty(name = "最大通知次数", notes = "")
    private Integer maxNotifyCount;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Time getStartTime() {
        return startTime;
    }

    public void setStartTime(Time startTime) {
        this.startTime = startTime;
    }

    public Time getEndTime() {
        return endTime;
    }

    public void setEndTime(Time endTime) {
        this.endTime = endTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * 规则名称
     */
    public String getRuleName() {
        return this.ruleName;
    }

    /**
     * 规则名称
     */
    public void setRuleName(String ruleName) {
        this.ruleName = ruleName;
    }

    /**
     * 规则编码(系统标识用)
     */
    public String getRuleCode() {
        return this.ruleCode;
    }

    /**
     * 规则编码(系统标识用)
     */
    public void setRuleCode(String ruleCode) {
        this.ruleCode = ruleCode;
    }

    /**
     * 规则描述
     */
    public String getDescription() {
        return this.description;
    }

    /**
     * 规则描述
     */
    public void setDescription(String description) {
        this.description = description;
    }

    public String getTargetType() {
        return targetType;
    }

    public void setTargetType(String targetType) {
        this.targetType = targetType;
    }

    public Integer getRepeatWindowMinutes() {
        return repeatWindowMinutes;
    }

    public void setRepeatWindowMinutes(Integer repeatWindowMinutes) {
        this.repeatWindowMinutes = repeatWindowMinutes;
    }

    public Integer getMaxNotifyCount() {
        return maxNotifyCount;
    }

    public void setMaxNotifyCount(Integer maxNotifyCount) {
        this.maxNotifyCount = maxNotifyCount;
    }
}