package com.bixww.sl.dto;

public class RiverMeanDto {
    private String stcd;
    private String stnm;
    private Double z;
    private Double q;
    // 警戒水位
    private Double wrz;
    // 警戒流量
    private Double wrq;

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

    public Double getZ() {
        return z;
    }

    public void setZ(Double z) {
        this.z = z;
    }

    public Double getQ() {
        return q;
    }

    public void setQ(Double q) {
        this.q = q;
    }

    public Double getWrz() {
        return wrz;
    }

    public void setWrz(Double wrz) {
        this.wrz = wrz;
    }

    public Double getWrq() {
        return wrq;
    }

    public void setWrq(Double wrq) {
        this.wrq = wrq;
    }
}
