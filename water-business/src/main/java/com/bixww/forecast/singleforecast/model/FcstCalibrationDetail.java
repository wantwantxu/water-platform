package com.bixww.forecast.singleforecast.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("ss_fcst_params_calibration_detail")
public class FcstCalibrationDetail {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long calibrationId;

    private String paramName;

    private Double paramValue;

    private Double valueMin;

    private Double valueMax;

    @TableField("is_fixed")
    private Integer isFixed;

    private Integer sort;
    private String createTime;
    private String updateTime;
}
