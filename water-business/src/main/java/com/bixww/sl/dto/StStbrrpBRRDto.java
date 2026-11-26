package com.bixww.sl.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class StStbrrpBRRDto {
    private String stcd;
    //站名
    private String stnm;
    //河流名
    private String rvnm;
    //乡镇
    private String regnm;
    //联系人
    private String people;
    //集雨面积
    private Integer drna;
    //出库流量
    private BigDecimal otq;
    //责任人名字
    private String dutyName;
    //责任人电话
    private String dutyTel;
    private String addvcd;

    //水位
    private String rz;

    private String sttp;
}
