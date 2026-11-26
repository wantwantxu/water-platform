package com.bixww.forecast.calibration.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("ss_fcst_params_calibration_detail")
public class SsFcstParamsCalibrationDetail {
    /** ID,; */
    @TableId(type = IdType.AUTO)
    private Integer id;
    /** 参数名称,; */
    private Integer calibrationId;
    /** 参数名称,; */
    private String paramName;
    /** 参数说明,; */
    private String paramDesc;
    /** 率定后的参数值,; */
    private BigDecimal paramValue;
    /** 参数最小值(率定约束),; */
    private BigDecimal valueMin;
    /** 参数最大值(率定约束),; */
    private BigDecimal valueMax;
    /** 单位,; */
    private String unit;
    /** 参数分类(如渗透、汇流、蒸发等),; */
    private String paramCategory;
    /** 是否固定(0可率定,1固定),; */
    private Integer isFixed;
    /** 显示顺序,; */
    private BigDecimal sort;
    /** 创建时间,; */
    private String createTime;
    /** 更新时间,; */
    private String updateTime;
}
