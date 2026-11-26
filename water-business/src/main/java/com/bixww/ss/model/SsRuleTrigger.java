package com.bixww.ss.model;

import com.baomidou.mybatisplus.annotation.TableName;

@TableName("SS_RULE_TRIGGER")
public class SsRuleTrigger {
    private String id;
    private String stcd;
    private String ruleType;
    private String ruleItem;
    private String ruleOperation;
    private Float ruleCritical;
    private String ruleAct;
    private String planId;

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

    public Float getRuleCritical() {
        return ruleCritical;
    }

    public void setRuleCritical(Float ruleCritical) {
        this.ruleCritical = ruleCritical;
    }

    public String getRuleAct() {
        return ruleAct;
    }

    public void setRuleAct(String ruleAct) {
        this.ruleAct = ruleAct;
    }

    public String getPlanId() {
        return planId;
    }

    public void setPlanId(String planId) {
        this.planId = planId;
    }
}
