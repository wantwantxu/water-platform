package com.bixww.threshold.vo;

import lombok.Data;
import javax.validation.constraints.*;

/**
* 水位和流量涨幅报警配置VO
*/
@Data
public class RiseThresholdVO {

    @NotBlank(message = "测站编码不能为空")
    private String stcd; // 测站编码

    @NotBlank(message = "测站名称不能为空")
    private String stnm; // 测站名称

    // 水位涨幅阈值(m)
    @DecimalMin(value = "0", message = "水位1小时涨幅阈值不能为负数")
    private Double waterOneHourRise; // 1小时水位涨幅

    @DecimalMin(value = "0", message = "水位3小时涨幅阈值不能为负数")
    private Double waterThreeHourRise; // 3小时水位涨幅

    @DecimalMin(value = "0", message = "水位12小时涨幅阈值不能为负数")
    private Double waterTwelveHourRise; // 12小时水位涨幅

    // 流量涨幅阈值(m³/s)
    @DecimalMin(value = "0", message = "流量1小时涨幅阈值不能为负数")
    private Double flowOneHourRise; // 1小时流量涨幅

    @DecimalMin(value = "0", message = "流量3小时涨幅阈值不能为负数")
    private Double flowThreeHourRise; // 3小时流量涨幅

    @DecimalMin(value = "0", message = "流量12小时涨幅阈值不能为负数")
    private Double flowTwelveHourRise; // 12小时流量涨幅


    private Integer notifyRuleId;
    private String notifyRuleName;
    private Integer status;

    /**
            * 验证至少配置了一个涨幅阈值
     */
    public boolean hasAnyRiseThreshold() {
        return waterOneHourRise != null || waterThreeHourRise != null || waterTwelveHourRise != null
                || flowOneHourRise != null || flowThreeHourRise != null || flowTwelveHourRise != null;
    }

    /**
            * 验证水位涨幅阈值有效性
     * 规则: 1h涨幅 ≤ 3h涨幅 ≤ 12h涨幅
     */
    public boolean validateWaterRiseThresholds() {
        if (waterOneHourRise != null && waterThreeHourRise != null && waterOneHourRise > waterThreeHourRise) {
            return false;
        }
        if (waterThreeHourRise != null && waterTwelveHourRise != null && waterThreeHourRise > waterTwelveHourRise) {
            return false;
        }
        return true;
    }

    /**
     * 验证流量涨幅阈值有效性
     * 规则: 1h涨幅 ≤ 3h涨幅 ≤ 12h涨幅
     */
    public boolean validateFlowRiseThresholds() {
        if (flowOneHourRise != null && flowThreeHourRise != null && flowOneHourRise > flowThreeHourRise) {
            return false;
        }
        if (flowThreeHourRise != null && flowTwelveHourRise != null && flowThreeHourRise > flowTwelveHourRise) {
            return false;
        }
        return true;
    }
}