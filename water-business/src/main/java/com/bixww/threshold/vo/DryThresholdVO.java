package com.bixww.threshold.vo;

import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;

/**
 * 枯水报警配置：水位/流量各四级（偏枯、黄、橙、红），判定方向为 ≤。
 * <p>阈值关系：红 &lt; 橙 &lt; 黄 &lt; 偏枯（阈值越小越严重）。</p>
 */
@Data
public class DryThresholdVO {

    @NotBlank(message = "测站编码不能为空")
    private String stcd;

    @NotBlank(message = "测站名称不能为空")
    private String stnm;

    @DecimalMin(value = "0", message = "水位偏枯阈值不能为负数")
    private Double waterDry;

    @DecimalMin(value = "0", message = "水位枯水黄色阈值不能为负数")
    private Double waterDryYellow;

    @DecimalMin(value = "0", message = "水位枯水橙色阈值不能为负数")
    private Double waterDryOrange;

    @DecimalMin(value = "0", message = "水位枯水红色阈值不能为负数")
    private Double waterDryRed;

    @DecimalMin(value = "0", message = "流量偏枯阈值不能为负数")
    private Double flowDry;

    @DecimalMin(value = "0", message = "流量枯水黄色阈值不能为负数")
    private Double flowDryYellow;

    @DecimalMin(value = "0", message = "流量枯水橙色阈值不能为负数")
    private Double flowDryOrange;

    @DecimalMin(value = "0", message = "流量枯水红色阈值不能为负数")
    private Double flowDryRed;

    private Integer notificationRuleId;
    private Integer notifyRuleId;
    private String notifyRuleName;
    private Integer status;

    public boolean validateWaterThresholds() {
        if (waterDryRed == null || waterDryOrange == null || waterDryYellow == null || waterDry == null) {
            return false;
        }
        return waterDryRed < waterDryOrange
                && waterDryOrange < waterDryYellow
                && waterDryYellow < waterDry;
    }

    public boolean validateFlowThresholds() {
        if (flowDryRed == null || flowDryOrange == null || flowDryYellow == null || flowDry == null) {
            return false;
        }
        return flowDryRed < flowDryOrange
                && flowDryOrange < flowDryYellow
                && flowDryYellow < flowDry;
    }

    public boolean hasAnyThreshold() {
        return waterDry != null || waterDryYellow != null || waterDryOrange != null || waterDryRed != null
                || flowDry != null || flowDryYellow != null || flowDryOrange != null || flowDryRed != null;
    }
}
