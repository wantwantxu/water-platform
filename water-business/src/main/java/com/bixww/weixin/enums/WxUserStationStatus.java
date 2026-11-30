package com.bixww.weixin.enums;

public enum WxUserStationStatus {
    NOT_APPROVE("0"), APPROVED("1");
    private String status;
    private WxUserStationStatus(String status) { this.status = status; }
    public String getStatus() { return this.status; }
}
