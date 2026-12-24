package com.bixww.forecast.api.model;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

/**
 * 洪峰滞时表;数据表的PO对象
 * @date : 2025-9-1
 */
@TableName("ss_fcst_peak_lag_time")
@Schema(description = "洪峰滞时表")
public class SsFcstPeakLagTime implements Serializable,Cloneable{
    /** ID */
    @TableId(type = IdType.AUTO)
    @ExcelIgnore
    @Schema(description ="主键ID", example = "1")
    private Integer id;

    @ExcelProperty(value = "r", index = 0)  // 第2列
    @Schema(description ="径流(mm)", example = "25.3")
    private Double r;  // 径流

    @ExcelProperty(value = "t", index = 1)  // 第3列
    @Schema(description ="洪峰滞时(小时)", example = "6.5")
    private Double lagHours;  // 洪峰滞时（小时）

    @ExcelIgnore
    @Schema(description ="对象ID", example = "obj001")
    private String objectsId;  // 对象ID

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Double getR() {
        return r;
    }

    public void setR(Double r) {
        this.r = r;
    }

    public Double getLagHours() {
        return lagHours;
    }

    public void setLagHours(Double lagHours) {
        this.lagHours = lagHours;
    }

    public String getObjectsId() {
        return objectsId;
    }

    public void setObjectsId(String objectsId) {
        this.objectsId = objectsId;
    }
}
