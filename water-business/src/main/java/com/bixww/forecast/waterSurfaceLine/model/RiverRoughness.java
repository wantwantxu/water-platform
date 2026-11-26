package com.bixww.forecast.waterSurfaceLine.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;


/**
 * 河道糙率实体类
 * 对应数据库表：ss_river_roughness
 * 保存河道断面不同横向段的曼宁糙率
 */
@Data
@TableName("ss_river_roughness")
public class RiverRoughness {

    @TableId(type = IdType.AUTO)
    private Long id;                 // 自增ID，主键

    private String station;          // 对应断面桩号，与RiverCrossSection.station关联

    private Double fromX;        // 横断面起始横坐标（米）

    private Double toX;          // 横断面结束横坐标（米）

    private Double n;            // 曼宁糙率，用于水力计算
}