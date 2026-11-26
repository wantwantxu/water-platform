package com.bixww.forecast.giuh.dto;

import java.util.List;

public class IUHFlowPoint {

    /**
     * 时间戳
     */
    private String timestamp;

    /**
     * 分列卷积各部分流量 q(t-j)
     */
    private List<Double> parts;

    /**
     * 每行累加总流量 Q(t)
     */
    private Double totalQ;

    // ================== Getter & Setter ==================

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public List<Double> getParts() {
        return parts;
    }

    public void setParts(List<Double> parts) {
        this.parts = parts;
    }

    public Double getTotalQ() {
        return totalQ;
    }

    public void setTotalQ(Double totalQ) {
        this.totalQ = totalQ;
    }

    // ================== 可选：toString() ==================
    @Override
    public String toString() {
        return "IUHFlowPoint{" +
                "timestamp=" + timestamp +
                ", parts=" + parts +
                ", totalQ=" + totalQ +
                '}';
    }
}
