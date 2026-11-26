package com.bixww.sl.dto;
import lombok.Data;
import java.util.Date;

@Data
public class StZqrlBModel {

     //测站编码
    private String stcd;

     //曲线名称
    private String lnnm;

    //启用时间
    private Date bgtm;

    //点序号
    private String ptno;

    //水位
    private String z;

    //流量
    private String q;

    //备注
    private String comments;

    //时间戳
    private Date moditime;

    //测站名称
    private String stnm;
    //序号
    private int order;


}
