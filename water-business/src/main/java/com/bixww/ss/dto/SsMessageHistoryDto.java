package com.bixww.ss.dto;

import lombok.Data;

import java.util.Date;

@Data
public class SsMessageHistoryDto {

    private Integer id;
    private String msgType;
    private String message;
    private String msgInfoType;
    private String msgInfoPhone;
    private Date tm;
    private String name;
    private String sendStatus;
    private String receiptStatus;
    private long eventId;
    private String eventType;
    private String msgId;
    private String comments;
    private String smsTag;

    private String auto;
    private String warnFlowId;
    private String warnType;
    private String msgGroup;
}
