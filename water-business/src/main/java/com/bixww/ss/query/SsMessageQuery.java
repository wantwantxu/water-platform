package com.bixww.ss.query;

import lombok.Data;

import java.util.List;

@Data
public class SsMessageQuery {
    private String stnm;
    private String msgType;
    private String startDate;
    private String endDate;
    private String name;
    private String sendStatus;
    private String stcd;


    /**
     *  推送人员
     **/
    private List<String> pushPersonnelList;

    /**
     *  手机号
     **/
    private String tel;

    /**
     *  通知范围
     */
    private String warnScope;

    /**
     *  通知方式
     */
    private String sendType;

    /**
     * 运算符
     */
    private String operatorType;

    /**
     * 报警值
     */
    private Double warnValue;
}
