package com.bixww.forecast.updown.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "上下游传播时间DTO")
public class UpdownPropagationTimeDto {

    @Schema(description ="上游站点编码", name = "上游站点编码")
    private String upStcd;

    @Schema(description ="下游站点编码", name = "下游站点编码")
    private String downStcd;

    @Schema(description ="要素类型", name = "要素类型")
    private String elementType;

    @Schema(description ="模型类型", name = "模型类型")
    private String modelType;

    @Schema(description ="数据起始时间", name = "数据起始时间")
    private LocalDateTime dataFrom;

    @Schema(description ="数据结束时间", name = "数据结束时间")
    private LocalDateTime dataTo;

    @Schema(description ="最小滞后时间", name = "最小滞后时间")
    private Integer lagMinutesMin;

    @Schema(description ="最大滞后时间", name = "最大滞后时间")
    private Integer lagMinutesMax;

    public String getUpStcd() {
        return upStcd;
    }

    public void setUpStcd(String upStcd) {
        this.upStcd = upStcd;
    }

    public String getDownStcd() {
        return downStcd;
    }

    public void setDownStcd(String downStcd) {
        this.downStcd = downStcd;
    }

    public String getElementType() {
        return elementType;
    }

    public void setElementType(String elementType) {
        this.elementType = elementType;
    }

    public String getModelType() {
        return modelType;
    }

    public void setModelType(String modelType) {
        this.modelType = modelType;
    }

    public LocalDateTime getDataFrom() {
        return dataFrom;
    }

    public void setDataFrom(LocalDateTime dataFrom) {
        this.dataFrom = dataFrom;
    }

    public LocalDateTime getDataTo() {
        return dataTo;
    }

    public void setDataTo(LocalDateTime dataTo) {
        this.dataTo = dataTo;
    }

    public Integer getLagMinutesMin() {
        return lagMinutesMin;
    }

    public void setLagMinutesMin(Integer lagMinutesMin) {
        this.lagMinutesMin = lagMinutesMin;
    }

    public Integer getLagMinutesMax() {
        return lagMinutesMax;
    }

    public void setLagMinutesMax(Integer lagMinutesMax) {
        this.lagMinutesMax = lagMinutesMax;
    }
}
