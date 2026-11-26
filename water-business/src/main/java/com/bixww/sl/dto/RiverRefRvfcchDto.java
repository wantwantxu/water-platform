package com.bixww.sl.dto;

import java.math.BigDecimal;

public class RiverRefRvfcchDto extends StRiverRDto{
    private BigDecimal wrz;
    private BigDecimal wrq;
    private BigDecimal grz;
    private BigDecimal grq;

    private Long stakeCode;
    private String wceType;
    private String wceCode;
    private String wceName;
    private String hasVideo;
    private String weight;
    private String hasZQRelation;

    public BigDecimal getWrz() {
        return wrz;
    }

    public void setWrz(BigDecimal wrz) {
        this.wrz = wrz;
    }

    public BigDecimal getWrq() {
        return wrq;
    }

    public void setWrq(BigDecimal wrq) {
        this.wrq = wrq;
    }

    public BigDecimal getGrz() {
        return grz;
    }

    public void setGrz(BigDecimal grz) {
        this.grz = grz;
    }

    public BigDecimal getGrq() {
        return grq;
    }

    public void setGrq(BigDecimal grq) {
        this.grq = grq;
    }

    public Long getStakeCode() {
        return stakeCode;
    }

    public void setStakeCode(Long stakeCode) {
        this.stakeCode = stakeCode;
    }

    public String getWceType() {
        return wceType;
    }

    public void setWceType(String wceType) {
        this.wceType = wceType;
    }

    public String getWceCode() {
        return wceCode;
    }

    public void setWceCode(String wceCode) {
        this.wceCode = wceCode;
    }

    public String getWceName() {
        return wceName;
    }

    public void setWceName(String wceName) {
        this.wceName = wceName;
    }

    public String getHasVideo() {
        return hasVideo;
    }

    public void setHasVideo(String hasVideo) {
        this.hasVideo = hasVideo;
    }

    public String getWeight() {
        return weight;
    }

    public void setWeight(String weight) {
        this.weight = weight;
    }

    public String getHasZQRelation() {
        return hasZQRelation;
    }

    public void setHasZQRelation(String hasZQRelation) {
        this.hasZQRelation = hasZQRelation;
    }
}
