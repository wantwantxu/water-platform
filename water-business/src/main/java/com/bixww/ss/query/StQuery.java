package com.bixww.ss.query;

import com.bixww.xcommon.vo.QueryParam;

public class StQuery extends QueryParam {

    private String id;

    private String name;

    private String addvcd;

    private Double lgtd;

    private Double lttd;

    private String addvnm;

    private String prepareTransfer;

    private String immediatelyTransfer;

    /**
     *  山洪沟名称
     **/
    private String ditchName;

    /**
     *  风险等级
     **/
    private String riskLevel;


    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddvcd() {
        return addvcd;
    }

    public void setAddvcd(String addvcd) {
        this.addvcd = addvcd;
    }

    public Double getLgtd() {
        return lgtd;
    }

    public void setLgtd(Double lgtd) {
        this.lgtd = lgtd;
    }

    public Double getLttd() {
        return lttd;
    }

    public void setLttd(Double lttd) {
        this.lttd = lttd;
    }

    public String getAddvnm() {
        return addvnm;
    }

    public void setAddvnm(String addvnm) {
        this.addvnm = addvnm;
    }

    public String getPrepareTransfer() {
        return prepareTransfer;
    }

    public void setPrepareTransfer(String prepareTransfer) {
        this.prepareTransfer = prepareTransfer;
    }

    public String getImmediatelyTransfer() {
        return immediatelyTransfer;
    }

    public void setImmediatelyTransfer(String immediatelyTransfer) {
        this.immediatelyTransfer = immediatelyTransfer;
    }

    public String getDitchName() {
        return ditchName;
    }

    public void setDitchName(String ditchName) {
        this.ditchName = ditchName;
    }

    public String getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }
}
