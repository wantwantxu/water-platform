package com.bixww.forecast.pa.model;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("ss_pa_plan_params")
public class SsPaPlanParams {
    @TableId(value ="id",type= IdType.AUTO)
    private Integer id;
    //方案Id
    private Integer planId;
    //分区Id
    private Integer partitionId;
    /**
     * 测站编码
     */
    private String stcd;
    /**
     * 测站名称
     */
    private String stnm;
    /**
     * 最大值
     */
    private BigDecimal maxValue;

    /**
     * 每月的k值
     */
    private BigDecimal k1;
    private BigDecimal k2;
    private BigDecimal k3;
    private BigDecimal k4;
    private BigDecimal k5;
    private BigDecimal k6;
    private BigDecimal k7;
    private BigDecimal k8;
    private BigDecimal k9;
    private BigDecimal k10;
    private BigDecimal k11;
    private BigDecimal k12;

}
