package com.bixww.forecast.objects.vo;

import com.bixww.forecast.objects.dto.FcstPlanRelStationDto;

import java.util.List;

public class AddFcstPlanAndStationVO {

    private Integer id;

    private Integer modelId;
    private String name;
    private String objectsId;

    private List<FcstPlanRelStationDto> relStationList;


    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getModelId() {
        return modelId;
    }

    public void setModelId(Integer modelId) {
        this.modelId = modelId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getObjectsId() {
        return objectsId;
    }

    public void setObjectsId(String objectsId) {
        this.objectsId = objectsId;
    }

    public List<FcstPlanRelStationDto> getRelStationList() {
        return relStationList;
    }

    public void setRelStationList(List<FcstPlanRelStationDto> relStationList) {
        this.relStationList = relStationList;
    }
}
