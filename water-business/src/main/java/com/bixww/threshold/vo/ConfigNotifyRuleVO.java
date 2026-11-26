package com.bixww.threshold.vo;

import java.sql.Time;
import java.util.List;

public class ConfigNotifyRuleVO {
    private Integer id;
    /** 规则名称 */
    private String ruleName;
    /** 规则编码(系统标识用) */
    private String ruleCode;
    /** 规则描述 */
    private String description;
    /** 每天开始通知时间 */
    private Time startTime;
    /** 每天结束通知时间 */
    private Time endTime;
    /** 状态控制 */
    private Integer status;
    /** 通知方式 */
    private List<ConfigNotifyRuleRouteVO> relNotifyRuleRoutes;


    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getRuleName() {
        return ruleName;
    }

    public void setRuleName(String ruleName) {
        this.ruleName = ruleName;
    }

    public String getRuleCode() {
        return ruleCode;
    }

    public void setRuleCode(String ruleCode) {
        this.ruleCode = ruleCode;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Time getStartTime() {
        return startTime;
    }

    public void setStartTime(Time startTime) {
        this.startTime = startTime;
    }

    public Time getEndTime() {
        return endTime;
    }

    public void setEndTime(Time endTime) {
        this.endTime = endTime;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public List<ConfigNotifyRuleRouteVO> getRelNotifyRuleRoutes() {
        return relNotifyRuleRoutes;
    }

    public void setRelNotifyRuleRoutes(List<ConfigNotifyRuleRouteVO> relNotifyRuleRoutes) {
        this.relNotifyRuleRoutes = relNotifyRuleRoutes;
    }

    /**
     * Validates that endTime is after startTime and there's at least 1 hour difference
     * @param startTime the start time
     * @param endTime the end time
     * @return true if valid, false otherwise
     */
    private boolean isValidTimeRange(Time startTime, Time endTime) {
        if (startTime == null || endTime == null) {
            return true; // Let other validation handle null cases
        }

        // Compare times
        if (endTime.before(startTime)) {
            return false;
        }

        // Calculate difference in milliseconds
        long diffMs = endTime.getTime() - startTime.getTime();
        long oneHourMs = 60 * 60 * 1000;

        return diffMs >= oneHourMs;
    }
}
