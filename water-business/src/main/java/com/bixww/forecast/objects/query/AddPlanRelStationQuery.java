package com.bixww.forecast.objects.query;

import com.bixww.sl.vo.StStbprpBVo;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "添加方案关联站点查询参数")
// 主类，用于接收整体请求参数
public class AddPlanRelStationQuery {
    // 计划名称
    @Schema(description ="计划名称", example = "方案1")
    private String planName;

    // 对象ID
    @Schema(description ="对象ID", example = "obj001")
    private String objectsId;

    // 模型ID
    @Schema(description ="模型ID", example = "1")
    private int modelId;

    // 站点列表
    @Schema(description ="站点列表")
    private List<StStbprpBVo> stationList;

    public String getPlanName() {
        return planName;
    }

    public void setPlanName(String planName) {
        this.planName = planName;
    }

    public String getObjectsId() {
        return objectsId;
    }

    public void setObjectsId(String objectsId) {
        this.objectsId = objectsId;
    }

    public int getModelId() {
        return modelId;
    }

    public void setModelId(int modelId) {
        this.modelId = modelId;
    }

    public List<StStbprpBVo> getStationList() {
        return stationList;
    }

    public void setStationList(List<StStbprpBVo> stationList) {
        this.stationList = stationList;
    }
}
