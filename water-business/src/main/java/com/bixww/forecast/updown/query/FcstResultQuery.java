package com.bixww.forecast.updown.query;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "预报结果查询条件")
public class FcstResultQuery {

    @Schema(description ="上游站点编码", name = "上游站点编码")
    private String upstcd;

    @Schema(description ="下游站点编码", name = "下游站点编码")
    private String downstcd;

    @Schema(description ="开始日期", name = "开始日期")
    private LocalDateTime startDate;

    @Schema(description ="结束日期", name = "结束日期")
    private LocalDateTime endDate;

    public String getUpstcd() {
        return upstcd;
    }

    public void setUpstcd(String upstcd) {
        this.upstcd = upstcd;
    }

    public String getDownstcd() {
        return downstcd;
    }

    public void setDownstcd(String downstcd) {
        this.downstcd = downstcd;
    }

    public LocalDateTime getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDateTime startDate) {
        this.startDate = startDate;
    }

    public LocalDateTime getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDateTime endDate) {
        this.endDate = endDate;
    }
}
