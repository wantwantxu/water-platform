package com.bixww.forecast.cascade.dto;

import lombok.Data;

@Data
public class MuskingumParams {
    private double k;   // 储蓄常数（小时或分钟）
    private double x;   // 加权系数（0~0.5）
    private double dt;  // 计算时间步长
}
