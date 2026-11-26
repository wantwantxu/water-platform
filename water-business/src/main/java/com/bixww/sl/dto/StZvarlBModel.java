package com.bixww.sl.dto;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class StZvarlBModel {

    //测站编码
    private String stcd;

    //施测时间
    private Date mstm;

   //点序号
    private BigDecimal ptno;

    //库水位
    private BigDecimal rz;

    //蓄水量
    private BigDecimal w;

    //水面面积
    private BigDecimal wsfa;

     //时间戳
    private Date moditime;
     //测站名称
    private String stnm;
     //序号
    private int order;



}
