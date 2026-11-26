package com.bixww.forecast.eval.dto;

import java.util.Date;

/**
 * 流量数据对象
 * - 可以表示实测流量或者预报流量
 */
public class FlowData {

    /** 数据时间 */
    private Date time;

    /** 流量值 */
    private Double flow;

    public FlowData() {
    }

    public FlowData(Date time, Double flow) {
        this.time = time;
        this.flow = flow;
    }

    public Date getTime() {
        return time;
    }

    public void setTime(Date time) {
        this.time = time;
    }

    public Double getFlow() {
        return flow;
    }

    public void setFlow(Double flow) {
        this.flow = flow;
    }

    @Override
    public String toString() {
        return "FlowData{" +
                "time=" + time +
                ", flow=" + flow +
                '}';
    }
}
