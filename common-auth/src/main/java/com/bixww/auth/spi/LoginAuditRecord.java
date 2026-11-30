package com.bixww.auth.spi;

import java.time.LocalDateTime;
import java.util.Objects;

public final class LoginAuditRecord {
    private final String userId;
    private final String username;
    private final String ipAddress;
    private final String userAgent;
    private final String module;
    private final String operation;
    private final String requestUri;
    private final String requestMethod;
    private final String classMethod;
    private final String requestParams;
    private final String logType;
    private final String status;
    private final String errorMessage;
    private final LocalDateTime createTime;

    public LoginAuditRecord(String userId, String username, String ipAddress, String userAgent,
                            String module, String operation, String requestUri, String requestMethod,
                            String classMethod, String requestParams, String logType, String status,
                            String errorMessage, LocalDateTime createTime) {
        this.userId = userId;
        this.username = username;
        this.ipAddress = ipAddress;
        this.userAgent = userAgent;
        this.module = module;
        this.operation = operation;
        this.requestUri = requestUri;
        this.requestMethod = requestMethod;
        this.classMethod = classMethod;
        this.requestParams = requestParams;
        this.logType = logType;
        this.status = status;
        this.errorMessage = errorMessage;
        this.createTime = createTime;
    }

    public String userId() { return userId; }
    public String username() { return username; }
    public String ipAddress() { return ipAddress; }
    public String userAgent() { return userAgent; }
    public String module() { return module; }
    public String operation() { return operation; }
    public String requestUri() { return requestUri; }
    public String requestMethod() { return requestMethod; }
    public String classMethod() { return classMethod; }
    public String requestParams() { return requestParams; }
    public String logType() { return logType; }
    public String status() { return status; }
    public String errorMessage() { return errorMessage; }
    public LocalDateTime createTime() { return createTime; }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof LoginAuditRecord)) return false;
        LoginAuditRecord that = (LoginAuditRecord) other;
        return Objects.equals(userId, that.userId)
                && Objects.equals(username, that.username)
                && Objects.equals(ipAddress, that.ipAddress)
                && Objects.equals(userAgent, that.userAgent)
                && Objects.equals(module, that.module)
                && Objects.equals(operation, that.operation)
                && Objects.equals(requestUri, that.requestUri)
                && Objects.equals(requestMethod, that.requestMethod)
                && Objects.equals(classMethod, that.classMethod)
                && Objects.equals(requestParams, that.requestParams)
                && Objects.equals(logType, that.logType)
                && Objects.equals(status, that.status)
                && Objects.equals(errorMessage, that.errorMessage)
                && Objects.equals(createTime, that.createTime);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, username, ipAddress, userAgent, module, operation, requestUri,
                requestMethod, classMethod, requestParams, logType, status, errorMessage, createTime);
    }

    @Override
    public String toString() {
        return "LoginAuditRecord[userId=" + userId + ", username=" + username
                + ", ipAddress=" + ipAddress + ", userAgent=" + userAgent
                + ", module=" + module + ", operation=" + operation
                + ", requestUri=" + requestUri + ", requestMethod=" + requestMethod
                + ", classMethod=" + classMethod + ", requestParams=" + requestParams
                + ", logType=" + logType + ", status=" + status
                + ", errorMessage=" + errorMessage + ", createTime=" + createTime + "]";
    }
}
