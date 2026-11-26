package com.bixww.notify.notifyRule.dto;

import com.bixww.notify.notifyRule.model.SsRelNotifyRuleRoute;

import java.sql.Time;
import java.util.List;

public class ConfigNotifyRuleAndRouteDTO {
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
    private String status;
    /** 重复报警时间窗口(分钟) */
    private Integer repeatWindowMinutes;
    /** 最大通知次数 */
    private Integer maxNotifyCount;
    /** 通知方式 */
    private List<ConfigNotifyRuleRouteDTO> relNotifyRuleRoutes;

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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<ConfigNotifyRuleRouteDTO> getRelNotifyRuleRoutes() {
        return relNotifyRuleRoutes;
    }

    public void setRelNotifyRuleRoutes(List<ConfigNotifyRuleRouteDTO> relNotifyRuleRoutes) {
        this.relNotifyRuleRoutes = relNotifyRuleRoutes;
    }

    public Integer getRepeatWindowMinutes() {
        return repeatWindowMinutes;
    }

    public void setRepeatWindowMinutes(Integer repeatWindowMinutes) {
        this.repeatWindowMinutes = repeatWindowMinutes;
    }

    public Integer getMaxNotifyCount() {
        return maxNotifyCount;
    }

    public void setMaxNotifyCount(Integer maxNotifyCount) {
        this.maxNotifyCount = maxNotifyCount;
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
