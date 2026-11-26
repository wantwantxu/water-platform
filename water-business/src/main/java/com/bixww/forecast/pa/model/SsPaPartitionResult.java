package com.bixww.forecast.pa.model;

import com.baomidou.mybatisplus.annotation.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@TableName("SS_PA_PARTITION_RESULT")
public class SsPaPartitionResult implements Serializable {

    @TableId(type = IdType.AUTO)
    private Integer id;

    /** 所属方案 */
    private Integer planId;

    /** 分区 ID */
    private Integer partitionId;

    /** 计算日期 */
    private Date calcDate;

    /** 分区 PA 值 */
    private BigDecimal partitionPa;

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

    public Integer getPartitionId() {
        return partitionId;
    }

    public void setPartitionId(Integer partitionId) {
        this.partitionId = partitionId;
    }

    public Date getCalcDate() {
        return calcDate;
    }

    public void setCalcDate(Date calcDate) {
        this.calcDate = calcDate;
    }

    public BigDecimal getPartitionPa() {
        return partitionPa;
    }

    public void setPartitionPa(BigDecimal partitionPa) {
        this.partitionPa = partitionPa;
    }
}
