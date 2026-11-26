package com.bixww.forecast.waterSurfaceLine.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 洪水水面线结果实体类
 * 对应数据库表：ss_fcst_water_surface_line
 * 保存洪水水面线计算得到的各断面水位
 */
@Data
@TableName("ss_fcst_water_surface_line")
public class WaterSurfaceLine {

    @TableId(type = IdType.AUTO)
    private Long id;                 // 自增ID，主键

    private String chainage;        // 河段或对象ID，用于关联洪水预报对象

    private String station;          // 对应断面桩号

    private LocalDateTime measureTime; // 水位测量或计算时间

    private Double waterLevel;    // 计算得到的水位（米）
}