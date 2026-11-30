package com.bixww.auth.sys.query;

import io.swagger.annotations.ApiModelProperty;

import java.util.Date;

/**
 * @description 查询参数
 * @author water-platform
 * @date 2020-10-28 23:57:31
 */
public class SysLogQuery {

    @ApiModelProperty("id")
    private String id;

    @ApiModelProperty("menu_id")
    private String menuId;

    @ApiModelProperty("menu_name")
    private String menuName;

    @ApiModelProperty("type")
    private String type;

    @ApiModelProperty("user_id")
    private String userId;

    @ApiModelProperty("user_name")
    private String userName;

    @ApiModelProperty("tm")
    private Date tm;

    @ApiModelProperty("uri")
    private String uri;

    @ApiModelProperty("ip")
    private String ip;

    @ApiModelProperty("column1")
    private String column1;

    @ApiModelProperty("column2")
    private String column2;

    @ApiModelProperty("column3")
    private String column3;

    @ApiModelProperty("browserName")
    private String browserName;

    @ApiModelProperty("systemName")
    private String systemName;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getMenuId() {
        return menuId;
    }

    public void setMenuId(String menuId) {
        this.menuId = menuId;
    }

    public String getMenuName() {
        return menuName;
    }

    public void setMenuName(String menuName) {
        this.menuName = menuName;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public Date getTm() {
        return tm;
    }

    public void setTm(Date tm) {
        this.tm = tm;
    }

    public String getUri() {
        return uri;
    }

    public void setUri(String uri) {
        this.uri = uri;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public String getColumn1() {
        return column1;
    }

    public void setColumn1(String column1) {
        this.column1 = column1;
    }

    public String getColumn2() {
        return column2;
    }

    public void setColumn2(String column2) {
        this.column2 = column2;
    }

    public String getColumn3() {
        return column3;
    }

    public void setColumn3(String column3) {
        this.column3 = column3;
    }

    public String getBrowserName() {
        return browserName;
    }

    public void setBrowserName(String browserName) {
        this.browserName = browserName;
    }

    public String getSystemName() {
        return systemName;
    }

    public void setSystemName(String systemName) {
        this.systemName = systemName;
    }
}
