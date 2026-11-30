package com.bixww.iot.dto;

import com.bixww.iot.model.SsIotThingEvent;
import com.bixww.iot.model.SsIotThingModel;
import com.bixww.iot.model.SsIotThingProperty;
import com.bixww.iot.model.SsIotThingServiceDef;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 物模型聚合 DTO：主表信息 + 属性/事件/服务三种子列表。
 * <p>
 * 用于 detail 接口整体返回、saveDetail 接口整体提交。
 * </p>
 */
@Data
@ApiModel("物模型详情")
public class SsIotThingModelDTO extends SsIotThingModel {

    @ApiModelProperty("属性列表")
    private List<SsIotThingProperty> properties;

    @ApiModelProperty("事件列表")
    private List<SsIotThingEvent> events;

    @ApiModelProperty("服务列表")
    private List<SsIotThingServiceDef> services;
}
