package com.bixww.auth.sys.query;

/**
 * ABAC数据访问策略查询参数
 */
public class SysDataPolicyQuery {

    /** 策略ID */
    private String id;

    /** 策略名称(模糊) */
    private String name;

    /** 绑定角色ID */
    private String roleId;

    /** ALLOW/DENY */
    private String effect;

    /** 当前页 */
    private Integer current;

    /** 每页大小 */
    private Integer size;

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

    public String getRoleId() {
        return roleId;
    }

    public void setRoleId(String roleId) {
        this.roleId = roleId;
    }

    public String getEffect() {
        return effect;
    }

    public void setEffect(String effect) {
        this.effect = effect;
    }

    public Integer getCurrent() {
        return current;
    }

    public void setCurrent(Integer current) {
        this.current = current;
    }

    public Integer getSize() {
        return size;
    }

    public void setSize(Integer size) {
        this.size = size;
    }
}
