package com.bixww.threshold.vo;

import javax.validation.constraints.NotBlank;

/**
 * 缺报报警配置。
 * <ul>
 *   <li>河道站段制缺报：{@link #sectionPeriod} = 1/2/4/8/12/24</li>
 *   <li>河道站连续缺报：{@link #hourlyContinuousCount}、{@link #onHourContinuousCount}</li>
 *   <li>雨量站缺平安报：{@link #heartbeatPeriod} = 1/2</li>
 * </ul>
 * 保存时由 {@link #warnType} 决定写入哪一类配置。
 */
public class MissingThresholdVO {
    @NotBlank(message = "站点编码必填")
    private String stcd;

    @NotBlank(message = "站点名称必填")
    private String stnm;

    /** periodic_missing / continuous_missing / heartBeat_missing */
    private String warnType;

    /** 河道站段制：1/2/4/8/12/24 */
    private Integer sectionPeriod;

    /** 1小时连续缺报次数阈值 */
    private Integer hourlyContinuousCount;

    /** 整点连续缺报次数阈值 */
    private Integer onHourContinuousCount;

    /** 雨量站平安报段制：1/2 */
    private Integer heartbeatPeriod;

    private Integer notifyRuleId;
    private String notifyRuleName;
    private Integer status;

    public String getStcd() {
        return stcd;
    }

    public void setStcd(String stcd) {
        this.stcd = stcd;
    }

    public String getStnm() {
        return stnm;
    }

    public void setStnm(String stnm) {
        this.stnm = stnm;
    }

    public String getWarnType() {
        return warnType;
    }

    public void setWarnType(String warnType) {
        this.warnType = warnType;
    }

    public Integer getSectionPeriod() {
        return sectionPeriod;
    }

    public void setSectionPeriod(Integer sectionPeriod) {
        this.sectionPeriod = sectionPeriod;
    }

    public Integer getHourlyContinuousCount() {
        return hourlyContinuousCount;
    }

    public void setHourlyContinuousCount(Integer hourlyContinuousCount) {
        this.hourlyContinuousCount = hourlyContinuousCount;
    }

    public Integer getOnHourContinuousCount() {
        return onHourContinuousCount;
    }

    public void setOnHourContinuousCount(Integer onHourContinuousCount) {
        this.onHourContinuousCount = onHourContinuousCount;
    }

    public Integer getHeartbeatPeriod() {
        return heartbeatPeriod;
    }

    public void setHeartbeatPeriod(Integer heartbeatPeriod) {
        this.heartbeatPeriod = heartbeatPeriod;
    }

    public Integer getNotifyRuleId() {
        return notifyRuleId;
    }

    public void setNotifyRuleId(Integer notifyRuleId) {
        this.notifyRuleId = notifyRuleId;
    }

    public String getNotifyRuleName() {
        return notifyRuleName;
    }

    public void setNotifyRuleName(String notifyRuleName) {
        this.notifyRuleName = notifyRuleName;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
