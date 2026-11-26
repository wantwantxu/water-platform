package com.bixww.forecast.updown.dto;

import io.swagger.v3.oas.annotations.media.Schema;


@Schema(description = "洪水传播路径DTO")
public class FloodPropagationPathDto {
    @Schema(description ="上游站点ID", name = "上游站点ID")
    private final String upstreamId;

    @Schema(description ="下游站点ID", name = "下游站点ID")
    private final String downstreamId;

    @Schema(description ="下游站点节点", name = "下游站点节点")
    private final StationNodeDto downstreamNode;

    @Schema(description ="传播时间", name = "传播时间")
    private final int travelTimeMinutes;

    public FloodPropagationPathDto(String upstreamId, String downstreamId, StationNodeDto downstreamNode, int travelTimeMinutes) {
        this.upstreamId = upstreamId;
        this.downstreamId = downstreamId;
        this.downstreamNode = downstreamNode;
        this.travelTimeMinutes = travelTimeMinutes;
    }

    public String getUpstreamId() { return upstreamId; }
    public String getDownstreamId() { return downstreamId; }
    public StationNodeDto getDownstreamNode() { return downstreamNode; }
    public int getTravelTimeMinutes() { return travelTimeMinutes; }
}
