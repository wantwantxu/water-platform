package com.bixww.forecast.updown.dto;

import io.swagger.v3.oas.annotations.media.Schema;


@Schema(description = "站点流量数据DTO")
public class GpStationFlowDTO {

    @Schema(description ="站点编码", name = "站点编码")
    private String stcd;

    @Schema(description ="站点名称", name = "站点名称")
    private String stnm;

    @Schema(description ="流量", name = "流量")
    private Float flow;

    @Schema(description ="时间", name = "时间")
    private String tm;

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

    public Float getFlow() {
        return flow;
    }

    public void setFlow(Float flow) {
        this.flow = flow;
    }

    public String getTm() {
        return tm;
    }

    public void setTm(String tm) {
        this.tm = tm;
    }
}
