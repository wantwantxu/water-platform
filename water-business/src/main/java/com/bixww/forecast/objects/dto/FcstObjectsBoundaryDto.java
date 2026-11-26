package com.bixww.forecast.objects.dto;

import com.bixww.sl.model.StStbprpB;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "预报对象边界DTO")
public class FcstObjectsBoundaryDto {
    @Schema(description ="对象ID", example = "obj001")
    private String objectsId;

    @Schema(description ="权重", example = "0.5")
    private BigDecimal weight;

    @Schema(description ="地理信息")
    private String geo;

    @Schema(description ="关联测站列表")
    private List<StStbprpB> relStcdList;

    @Schema(description ="关联网格集列表")
    private List<XYDto> relGridsetList;

    public String getObjectsId() {
        return objectsId;
    }

    public void setObjectsId(String objectsId) {
        this.objectsId = objectsId;
    }

    public BigDecimal getWeight() {
        return weight;
    }

    public void setWeight(BigDecimal weight) {
        this.weight = weight;
    }

    public List<XYDto> getRelGridsetList() {
        return relGridsetList;
    }

    public void setRelGridsetList(List<XYDto> relGridsetList) {
        this.relGridsetList = relGridsetList;
    }


    public String getGeo() {
        return geo;
    }

    public void setGeo(String geo) {
        this.geo = geo;
    }

    public List<StStbprpB> getRelStcdList() {
        return relStcdList;
    }

    public void setRelStcdList(List<StStbprpB> relStcdList) {
        this.relStcdList = relStcdList;
    }

    public List<XYDto> getRelNcList() {
        return relGridsetList;
    }

    public void setRelNcList(List<XYDto> relGridsetList) {
        this.relGridsetList = relGridsetList;
    }
}
