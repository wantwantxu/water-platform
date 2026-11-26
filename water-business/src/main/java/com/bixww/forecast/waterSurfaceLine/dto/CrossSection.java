package com.bixww.forecast.waterSurfaceLine.dto;

import java.util.List;

// CrossSection.java（断面）
public class CrossSection {
    private Long id;
    private String objectsId;
    private String chainage;
    private double slope;         // 底坡，可为空/0
    private List<Point> profile;  // geom_json 解析为 List<Point>，Point{x,z}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getObjectsId() {
        return objectsId;
    }

    public void setObjectsId(String objectsId) {
        this.objectsId = objectsId;
    }

    public String getChainage() {
        return chainage;
    }

    public void setChainage(String chainage) {
        this.chainage = chainage;
    }

    public double getSlope() {
        return slope;
    }

    public void setSlope(double slope) {
        this.slope = slope;
    }

    public List<Point> getProfile() {
        return profile;
    }

    public void setProfile(List<Point> profile) {
        this.profile = profile;
    }
}