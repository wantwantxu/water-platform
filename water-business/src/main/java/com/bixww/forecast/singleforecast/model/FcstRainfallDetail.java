package com.bixww.forecast.singleforecast.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("ss_fcst_rainfall_detail")
public class FcstRainfallDetail {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("scenario_id")
    private Long scenarioId;

    private Integer step;

    private LocalDateTime tm;

    private Double rainfall;
}
