package com.bixww.forecast.singleforecast.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 单站预报演示历史样本表（联合主键 stcd + tm，仅用于只读查询）。
 */
@Data
@TableName("ss_fcst_history_sample")
public class FcstHistorySample {

    private String stcd;

    private LocalDateTime tm;

    private Double rainfall;

    private Double evaporation;

    private Double q;

    private Double z;

    private String source;
}
