package com.bixww.sl.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StRsvrRMoreDto {
    /**
     * 编码
     */
    private String stcd;
    /**
     * 测站类型
     */
    private String sttp;
    /**
     * 站名
     */
    private String stnm;
    /**
     * 水系
     */
    private String hnnm;
    /**
     * 河流
     */
    private String rvnm;
    /**
     * 地址
     */
    private String stlc;
    /**
     * 时间
     */
    private String tm;
    /**
     * 水位
     */
    private Double rz;
    /**
     * 入库流量
     */
    private Double inq;
    /**
     * 蓄水量
     */
    private Double w;
    /**
     * 出库流量
     */
    private Double otq;
    /**
     * 水库类型
     */
    private String rsvrtp;
    /**
     * 正常水位
     */
    private Double normz;
    /**
     * 校核水位
     */
    private Double ckflz;
    /**
     * 设计水位
     */
    private Double dsflz;
    /**
     * 汛限水位
     */
    private Double fsltdz;
    /**
     * 汛限库容
     */
    private Double fsltdw;
    /**
     * 防洪库容
     */
    private Double fldcp;
    /**
     * 总库容
     */
    private Double ttcp;

    private String addvcd;


}
