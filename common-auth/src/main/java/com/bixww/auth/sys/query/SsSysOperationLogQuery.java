package com.bixww.auth.sys.query;

import io.swagger.annotations.ApiModelProperty;

/**
 * 操作日志查询参数
 */
public class SsSysOperationLogQuery {

    @ApiModelProperty("操作用户名")
    private String username;

    @ApiModelProperty("操作IP")
    private String ipAddress;

    @ApiModelProperty("操作模块")
    private String module;

    @ApiModelProperty("操作类型")
    private String operation;

    @ApiModelProperty("请求方法")
    private String requestMethod;

    @ApiModelProperty("日志类型")
    private String logType;

    @ApiModelProperty("状态：0=失败，1=成功")
    private String status;

    @ApiModelProperty("开始时间 yyyy-MM-dd HH:mm:ss")
    private String startTime;

    @ApiModelProperty("结束时间 yyyy-MM-dd HH:mm:ss")
    private String endTime;

    @ApiModelProperty("页码")
    private Long pageNo;

    @ApiModelProperty("每页条数")
    private Long pageSize;

    @ApiModelProperty("页码（兼容 current）")
    private Long current;

    @ApiModelProperty("每页条数（兼容 size）")
    private Long size;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getModule() {
        return module;
    }

    public void setModule(String module) {
        this.module = module;
    }

    public String getOperation() {
        return operation;
    }

    public void setOperation(String operation) {
        this.operation = operation;
    }

    public String getRequestMethod() {
        return requestMethod;
    }

    public void setRequestMethod(String requestMethod) {
        this.requestMethod = requestMethod;
    }

    public String getLogType() {
        return logType;
    }

    public void setLogType(String logType) {
        this.logType = logType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public Long getPageNo() {
        return pageNo;
    }

    public void setPageNo(Long pageNo) {
        this.pageNo = pageNo;
    }

    public Long getPageSize() {
        return pageSize;
    }

    public void setPageSize(Long pageSize) {
        this.pageSize = pageSize;
    }

    public Long getCurrent() {
        return current;
    }

    public void setCurrent(Long current) {
        this.current = current;
    }

    public Long getSize() {
        return size;
    }

    public void setSize(Long size) {
        this.size = size;
    }
}
