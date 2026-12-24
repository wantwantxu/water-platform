package com.bixww.forecast.singleforecast.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.bixww.forecast.singleforecast.handler.JsonbStringTypeHandler;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName(value = "ss_fcst_params_calibration_config", autoResultMap = true)
public class FcstCalibrationConfig {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String schemeName;
    private String modelKey;
    private String stcd;
    private String upstreamStcd;
    private String resultScore;
    private String status;
    private LocalDateTime calibrationStart;
    private LocalDateTime calibrationEnd;
    private LocalDateTime validationStart;
    private LocalDateTime validationEnd;

    @TableField(value = "metrics_json", typeHandler = JsonbStringTypeHandler.class)
    private String metricsJson;

    @TableField(value = "convergence_json", typeHandler = JsonbStringTypeHandler.class)
    private String convergenceJson;

    private String dataSource;
    private String errorMessage;
    private Long runId;
    private String updateTime;
    private String createTime;

    @TableField("lag_hours")
    private Integer lagHours;

    @TableField("coefficient_a")
    private Double coefficientA;

    @TableField("coefficient_b")
    private Double coefficientB;
}
