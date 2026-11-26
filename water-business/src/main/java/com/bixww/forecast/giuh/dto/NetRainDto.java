package com.bixww.forecast.giuh.dto;

import lombok.Data;

@Data
public class NetRainDto {
    private String tm;        // 时间字符串，例如 "2025-11-11 14"
    private Double netrain;   // 降雨量 mm
}
