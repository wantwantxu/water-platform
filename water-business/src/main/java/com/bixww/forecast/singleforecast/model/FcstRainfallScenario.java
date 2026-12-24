package com.bixww.forecast.singleforecast.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("ss_fcst_rainfall_scenario")
public class FcstRainfallScenario {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String stcd;

    @TableField("scenario_name")
    private String scenarioName;

    private String source;

    @TableField("start_time")
    private LocalDateTime startTime;

    private Integer hours;

    private Long seed;

    private String status;

    @TableField("created_by")
    private String createdBy;

    @TableField("create_time")
    private LocalDateTime createTime;
}
