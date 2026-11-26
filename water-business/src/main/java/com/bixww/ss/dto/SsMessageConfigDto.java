package com.bixww.ss.dto;

import lombok.Data;

import java.util.List;

@Data
public class SsMessageConfigDto {

    private Integer id;

    private String msgType;

    private String stcd;

    private String stnm;

    // 测站类型
    private String sttp;

    // 通知方式
    private String sendType;

    //接收人
    private String receiptPerson;

    //联系方式
    private String contactWay;

    private List<String> stcdList;

    private List<String> msgTypeList;

    private List<String> pushPersonnelList;

    private String inside;
}
