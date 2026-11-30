package com.bixww.ss.dto;
public class SsPaProjectManageDto {

    private String id;
    /**
     * 流域ID
     */
    private String bsnmId;
    /**
     * 方案名称
     */
    private String projectName;

    /**
     * 面PA系数
     */
    private String paCoefficiemnt;

    /**
     * 时间
     */
    private String tm;

    //序号
    private int order;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }


    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getPaCoefficiemnt() {
        return paCoefficiemnt;
    }

    public void setPaCoefficiemnt(String paCoefficiemnt) {
        this.paCoefficiemnt = paCoefficiemnt;
    }

    public String getTm() {
        return tm;
    }

    public void setTm(String tm) {
        this.tm = tm;
    }

    public int getOrder() {
        return order;
    }

    public void setOrder(int order) {
        this.order = order;
    }

    public String getBsnmId() {
        return bsnmId;
    }

    public void setBsnmId(String bsnmId) {
        this.bsnmId = bsnmId;
    }
}
