package com.bixww.duty.dto;

import java.util.List;

public class StationWithWarnTypesDTO {
    private String stcd;
    private String stnm;
    private String rvnm;
    private String hnnm;
    private String bsnm;
    private Double lgtd;
    private Double lttd;
    private String stlc;
    private String addvcd;
    private List<WarnTypeInfoDTO> warnTypes;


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

    public String getRvnm() {
        return rvnm;
    }

    public void setRvnm(String rvnm) {
        this.rvnm = rvnm;
    }

    public String getHnnm() {
        return hnnm;
    }

    public void setHnnm(String hnnm) {
        this.hnnm = hnnm;
    }

    public String getBsnm() {
        return bsnm;
    }

    public void setBsnm(String bsnm) {
        this.bsnm = bsnm;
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

    public String getStlc() {
        return stlc;
    }

    public void setStlc(String stlc) {
        this.stlc = stlc;
    }

    public String getAddvcd() {
        return addvcd;
    }

    public void setAddvcd(String addvcd) {
        this.addvcd = addvcd;
    }

    public List<WarnTypeInfoDTO> getWarnTypes() {
        return warnTypes;
    }

    public void setWarnTypes(List<WarnTypeInfoDTO> warnTypes) {
        this.warnTypes = warnTypes;
    }
}