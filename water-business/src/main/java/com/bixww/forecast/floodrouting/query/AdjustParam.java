package com.bixww.forecast.floodrouting.query;

/**
 * 节点流量自定义调整参数。
 *
 * @author 徐旺旺
 * @since 2026/4/15 10:00
 */
public class AdjustParam {

    /** 站点/对象编码 */
    private String objectsId;

    /** 调整断面出库流量值（m³/s） */
    private Double flow;

    /** 调整时刻（时间步序号，从 1 开始；null 表示全部时刻生效） */
    private Integer moment;

    public String getObjectsId() {
        return objectsId;
    }

    public void setObjectsId(String objectsId) {
        this.objectsId = objectsId;
    }

    public Double getFlow() {
        return flow;
    }

    public void setFlow(Double flow) {
        this.flow = flow;
    }

    public Integer getMoment() {
        return moment;
    }

    public void setMoment(Integer moment) {
        this.moment = moment;
    }
}
