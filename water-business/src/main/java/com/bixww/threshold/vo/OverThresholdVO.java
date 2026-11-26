package com.bixww.threshold.vo;

import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;

/**
 * 洪水超阈值配置：水位/流量起涨～超保（不含枯水）。
 */
@Data
public class OverThresholdVO {

    @NotBlank(message = "测站编码不能为空")
    private String stcd;

    @NotBlank(message = "测站名称不能为空")
    private String stnm;

    @DecimalMin(value = "0", message = "水位起涨阈值不能为负数")
    private Double waterStartRise;

    @DecimalMin(value = "0", message = "水位显涨阈值不能为负数")
    private Double waterVisibleRise;

    @DecimalMin(value = "0", message = "水位超警阈值不能为负数")
    private Double waterOverWarning;

    @DecimalMin(value = "0", message = "水位超保阈值不能为负数")
    private Double waterOverGuarantee;

    @DecimalMin(value = "0", message = "流量起涨阈值不能为负数")
    private Double flowStartRise;

    @DecimalMin(value = "0", message = "流量显涨阈值不能为负数")
    private Double flowVisibleRise;

    @DecimalMin(value = "0", message = "流量超警阈值不能为负数")
    private Double flowOverWarning;

    @DecimalMin(value = "0", message = "流量超保阈值不能为负数")
    private Double flowOverGuarantee;

    private Integer notificationRuleId;
    private Integer notifyRuleId;
    private String notifyRuleName;
    private Integer status;

    public boolean validateWaterThresholds() {
        if (waterStartRise == null || waterVisibleRise == null
                || waterOverWarning == null || waterOverGuarantee == null) {
            return false;
        }
        return waterStartRise < waterVisibleRise
                && waterVisibleRise < waterOverWarning
                && waterOverWarning < waterOverGuarantee;
    }

    public boolean validateFlowThresholds() {
        if (flowStartRise == null || flowVisibleRise == null
                || flowOverWarning == null || flowOverGuarantee == null) {
            return false;
        }
        return flowStartRise < flowVisibleRise
                && flowVisibleRise < flowOverWarning
                && flowOverWarning < flowOverGuarantee;
    }

    public boolean hasAnyThreshold() {
        return waterStartRise != null || waterVisibleRise != null
                || waterOverWarning != null || waterOverGuarantee != null
                || flowStartRise != null || flowVisibleRise != null
                || flowOverWarning != null || flowOverGuarantee != null;
    }
}
