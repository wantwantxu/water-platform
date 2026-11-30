package com.bixww.auth.sys.dto;

import io.swagger.annotations.ApiModelProperty;

/**
 * @author water-platform
 * @description 登录参数
 * @date 2020/04/18 21:28
 */
public class SysUserLoginDto {
    @ApiModelProperty("用户名")
    private String username;

    @ApiModelProperty("密码")
    private String password;
    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}
