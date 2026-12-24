package com.bixww.forecast.singleforecast.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.bixww.forecast.singleforecast.handler.JsonbStringTypeHandler;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName(value = "ss_fcst_forecast_run", autoResultMap = true)
public class FcstForecastRun {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String modelKey;
    private String stcd;
    private String upstreamStcd;
    private Long scenarioId;
    private Long calibrationId;
    private String runType;
    private String status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    @TableField(value = "request_json", typeHandler = JsonbStringTypeHandler.class)
    private String requestJson;

    @TableField(value = "result_json", typeHandler = JsonbStringTypeHandler.class)
    private String resultJson;

    @TableField(value = "summary_json", typeHandler = JsonbStringTypeHandler.class)
    private String summaryJson;

    @TableField(value = "metrics_json", typeHandler = JsonbStringTypeHandler.class)
    private String metricsJson;

    private String dataSource;
    private String createdBy;
    private LocalDateTime createTime;
    private String errorMessage;
}
