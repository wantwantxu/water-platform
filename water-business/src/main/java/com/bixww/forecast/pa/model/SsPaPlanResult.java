package com.bixww.forecast.pa.model;

import com.baomidou.mybatisplus.annotation.*;
import java.io.Serializable;
import java.math.BigDecimal;

@TableName("ss_pa_plan_result")
public class SsPaPlanResult implements Serializable {

    @TableId(type = IdType.AUTO)
    private Integer id;

    /** 方案 ID */
    private Integer planId;

    /** 计算日期 */
    private String calcTime;

    /** 最终 PA（所有分区 PA 之和） */
    private BigDecimal finalPa;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getPlanId() {
        return planId;
    }

    public void setPlanId(Integer planId) {
        this.planId = planId;
    }

    public String getCalcTime() {
        return calcTime;
    }

    public void setCalcTime(String calcTime) {
        this.calcTime = calcTime;
    }

    public BigDecimal getFinalPa() {
        return finalPa;
    }

    public void setFinalPa(BigDecimal finalPa) {
        this.finalPa = finalPa;
    }
}
