package com.bixww.video.ss.query;

import java.util.List;

public class SsVideoQuery {

    private String stcd;
    private String stnm;
    private String name;
    private String regionName;
    private String comments;
    private String resourceType;

    private List<String> indexCodeList;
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRegionName() {
        return regionName;
    }

    public void setRegionName(String regionName) {
        this.regionName = regionName;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public String getResourceType() {
        return resourceType;
    }

    public void setResourceType(String resourceType) {
        this.resourceType = resourceType;
    }

    public List<String> getIndexCodeList() {
        return indexCodeList;
    }

    public void setIndexCodeList(List<String> indexCodeList) {
        this.indexCodeList = indexCodeList;
    }
}
