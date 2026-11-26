package com.bixww.forecast.updown.query;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "站点流量查询条件")
public class GpStationFlowQuery {
    @Schema(description ="站点编码", name = "站点编码")
    private String stcd;

    @Schema(description ="大于时间", name = "大于时间")
    private LocalDateTime gtTm;

    public String getStcd() {
        return stcd;
    }

    public void setStcd(String stcd) {
        this.stcd = stcd;
    }

    public LocalDateTime getGtTm() {
        return gtTm;
    }

    public void setGtTm(LocalDateTime gtTm) {
        this.gtTm = gtTm;
    }
}
