package com.bixww.auth.sys.model;

import com.baomidou.mybatisplus.annotation.TableName;

import java.util.Date;

/**
 * ABAC数据访问策略表
 */
@TableName("ss_sys_data_policy")
public class SysDataPolicy {

    /** 策略ID */
    private String id;

    /** 策略名称 */
    private String name;

    /** 策略描述 */
    private String description;

    /** 策略表达式: 如 basin_code:CHANGJIANG AND type:RR */
    private String expression;

    /** 优先级(越大越优先) */
    private Integer priority;

    /** ALLOW/DENY */
    private String effect;

    /** 绑定角色ID(NULL=全局策略) */
    private String roleId;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getExpression() {
        return expression;
    }

    public void setExpression(String expression) {
        this.expression = expression;
    }

    public Integer getPriority() {
        return priority;
    }

    public void setPriority(Integer priority) {
        this.priority = priority;
    }

    public String getEffect() {
        return effect;
    }

    public void setEffect(String effect) {
        this.effect = effect;
    }

    public String getRoleId() {
        return roleId;
    }

    public void setRoleId(String roleId) {
        this.roleId = roleId;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }
}
