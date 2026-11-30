package com.bixww.weixin.enums;

public enum WxUserStatus {
    NOT_APPROVE("0"), APPROVED("1");
    private String status;
    private WxUserStatus(String status) { this.status = status; }
    public String getStatus() { return this.status; }
}
