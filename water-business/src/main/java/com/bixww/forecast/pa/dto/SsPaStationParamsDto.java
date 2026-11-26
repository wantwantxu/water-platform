package com.bixww.forecast.pa.dto;

public class SsPaStationParamsDto {
    private String id;
    /**
     * 测站编码
     */
    private String stcd;
    /**
     * 测站名称
     */
    private String stnm;

    /**
     * 面PA系数
     */
    private String paCoefficiemnt;

    /**
     * 最大值
     */
    private String maxValue;

    /**
     * 月份
     */
    private String mayK;
    private String junK;
    private String juiK;
    private String augK;
    private String sepK;
    private String octK;

    //序号
    private int order;
    /**
     * 方案名称
     */
    private String projectName;

    private String projectId;

    /**
     * 流域ID
     */
    private String bsnmId;

    //分区Id
    private String areaId;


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

    public String getStnm() {
        return stnm;
    }

    public void setStnm(String stnm) {
        this.stnm = stnm;
    }

    public String getPaCoefficiemnt() {
        return paCoefficiemnt;
    }

    public void setPaCoefficiemnt(String paCoefficiemnt) {
        this.paCoefficiemnt = paCoefficiemnt;
    }

    public String getMaxValue() {
        return maxValue;
    }

    public void setMaxValue(String maxValue) {
        this.maxValue = maxValue;
    }

    public String getMayK() {
        return mayK;
    }

    public void setMayK(String mayK) {
        this.mayK = mayK;
    }

    public String getJunK() {
        return junK;
    }

    public void setJunK(String junK) {
        this.junK = junK;
    }

    public String getJuiK() {
        return juiK;
    }

    public void setJuiK(String juiK) {
        this.juiK = juiK;
    }

    public String getAugK() {
        return augK;
    }

    public void setAugK(String augK) {
        this.augK = augK;
    }

    public String getSepK() {
        return sepK;
    }

    public void setSepK(String sepK) {
        this.sepK = sepK;
    }

    public String getOctK() {
        return octK;
    }

    public void setOctK(String octK) {
        this.octK = octK;
    }

    public int getOrder() {
        return order;
    }

    public void setOrder(int order) {
        this.order = order;
    }

    public String getProjectId() {
        return projectId;
    }

    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getBsnmId() {
        return bsnmId;
    }

    public void setBsnmId(String bsnmId) {
        this.bsnmId = bsnmId;
    }

    public String getAreaId() {
        return areaId;
    }

    public void setAreaId(String areaId) {
        this.areaId = areaId;
    }
}
