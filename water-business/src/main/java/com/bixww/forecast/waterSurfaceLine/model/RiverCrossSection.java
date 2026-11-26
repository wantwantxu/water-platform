package com.bixww.forecast.waterSurfaceLine.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 河道断面实体类
 * 对应数据库表：ss_river_cross_section
 * 保存河道各断面几何信息，用于洪水水面线计算
 */
@Data
@TableName("ss_river_cross_section")
public class RiverCrossSection {

    @TableId(type = IdType.AUTO)
    private Long id;                 // 自增ID，主键

    private String objectsId;        // 河段或对象ID，用于关联洪水预报对象

    private String chainage;          // 断面桩号，如“0+500”，用于标识断面位置

    private String geomJson;         // 横断面坐标JSON字符串 [{"x":0,"z":53},{"x":5,"z":52.8},...]，表示河床形状

    private BigDecimal slope;        // 河底坡降（可用于水力计算）

    private LocalDateTime updateTime; // 数据更新时间
}