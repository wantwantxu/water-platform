package com.bixww.ss.query;

import io.swagger.annotations.ApiModelProperty;

/**
 * 查询参数
 */
public class SsRuleTriggerQuery {
    @ApiModelProperty("id")
    private String id;

    @ApiModelProperty("测站编码")
    private String stcd;

    @ApiModelProperty("规则类型")
    private String ruleType;

    @ApiModelProperty("规则指标")
    private String ruleItem;

    @ApiModelProperty("规则操作")
    private String ruleOperation;

    @ApiModelProperty("规则临界值")
    private double ruleCritical;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getStcd() {
        return stcd;
    }

    public void setStcd(String stcd) {
        this.stcd = stcd;
    }

    public String getRuleType() {
        return ruleType;
    }

    public void setRuleType(String ruleType) {
        this.ruleType = ruleType;
    }

    public String getRuleItem() {
        return ruleItem;
    }

    public void setRuleItem(String ruleItem) {
        this.ruleItem = ruleItem;
    }

    public String getRuleOperation() {
        return ruleOperation;
    }

    public void setRuleOperation(String ruleOperation) {
        this.ruleOperation = ruleOperation;
    }

    public double getRuleCritical() {
        return ruleCritical;
    }

    public void setRuleCritical(double ruleCritical) {
        this.ruleCritical = ruleCritical;
    }
}
