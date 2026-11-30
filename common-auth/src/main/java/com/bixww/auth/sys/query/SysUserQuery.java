package com.bixww.auth.sys.query;

import io.swagger.annotations.ApiModelProperty;

import java.util.Date;

/**
 * @description 系统用户查询参数
 * @author water-platform
 * @date 2020-04-23 10:33:42
 */
public class SysUserQuery {

    @ApiModelProperty("id")
    private String id;

    @ApiModelProperty("邮箱")
    private String email;

    @ApiModelProperty("状态：1启用、0禁用")
    private Long enabled;

    @ApiModelProperty("用户名")
    private String username;

    @ApiModelProperty("密码")
    private String password;

    @ApiModelProperty("部门名称")
    private Long deptId;

    @ApiModelProperty("手机号码")
    private String phone;

    @ApiModelProperty("name")
    private String name;

    @ApiModelProperty("sex")
    private String sex;

    @ApiModelProperty("登录时间")
    private Date loginDate;

    @ApiModelProperty("登录ip")
    private String loginIp;

    @ApiModelProperty("最后登录ip")
    private String lastLoginIp;

    @ApiModelProperty("登录失败次数")
    private Integer failedLoginAttempts;

    @ApiModelProperty("是否锁定用户")
    private Integer lockout;

    @ApiModelProperty("微信id")
    private String wechatId;

    @ApiModelProperty("行政区划")
    private String addvcd;

    //状态
    private String status;

    /**
     *  旧密码
     **/
    private String oldPass;

    /**
     *  token
     **/
    private String token;

    private String code;
    private String codeId;



    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Long getEnabled() {
        return enabled;
    }

    public void setEnabled(Long enabled) {
        this.enabled = enabled;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Long getDeptId() {
        return deptId;
    }

    public void setDeptId(Long deptId) {
        this.deptId = deptId;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSex() {
        return sex;
    }

    public void setSex(String sex) {
        this.sex = sex;
    }

    public Date getLoginDate() {
        return loginDate;
    }

    public void setLoginDate(Date loginDate) {
        this.loginDate = loginDate;
    }

    public String getLoginIp() {
        return loginIp;
    }

    public void setLoginIp(String loginIp) {
        this.loginIp = loginIp;
    }

    public String getLastLoginIp() {
        return lastLoginIp;
    }

    public void setLastLoginIp(String lastLoginIp) {
        this.lastLoginIp = lastLoginIp;
    }

    public Integer getFailedLoginAttempts() {
        return failedLoginAttempts;
    }

    public void setFailedLoginAttempts(Integer failedLoginAttempts) {
        this.failedLoginAttempts = failedLoginAttempts;
    }

    public Integer getLockout() {
        return lockout;
    }

    public void setLockout(Integer lockout) {
        this.lockout = lockout;
    }

    public String getWechatId() {
        return wechatId;
    }

    public void setWechatId(String wechatId) {
        this.wechatId = wechatId;
    }

    public String getAddvcd() {
        return addvcd;
    }

    public void setAddvcd(String addvcd) {
        this.addvcd = addvcd;
    }

    public String getOldPass() {
        return oldPass;
    }
    public void setOldPass(String oldPass) {
        this.oldPass = oldPass;
    }

    public String getToken() {
        return token;
    }
    public void setToken(String token) {
        this.token = token;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getCodeId() {
        return codeId;
    }

    public void setCodeId(String codeId) {
        this.codeId = codeId;
    }
}
