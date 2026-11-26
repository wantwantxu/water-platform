package com.bixww.forecast.giuh.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 地貌单位线法（IUH）输入数据传输对象
 * 用于描述流域的地形参数、降雨、单位线等信息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LandformFlowDto implements Serializable {

    /**
     * 流域编码
     */
    private String basinId;

    /**
     * 流域名称
     */
    private String basinName;

    /**
     * 流域面积（km²）
     */
    private Double area;

    /**
     * 时间步长（小时）
     * 如 0.25 表示 15分钟，0.5 表示 30分钟，1 表示 1小时
     */
    private Double dt;

    /**
     * 降雨序列（mm）
     */
    private List<Double> rainfallSeries;

    /**
     * IUH 单位线（流量响应系数）
     * 通常单位为 1/h，对应单位降雨 1mm 在该流域的出流响应
     */
    private List<Double> iuhSeries;

    /**
     * 净雨序列（mm）
     * 可以在外部计算好，也可以在服务里动态求
     */
    private List<Double> effectiveRainfallSeries;

    /**
     * 模拟得到的流量序列（m³/s）
     */
    private List<Double> flowSeries;
}
