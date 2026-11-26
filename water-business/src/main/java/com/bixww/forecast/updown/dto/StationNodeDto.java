package com.bixww.forecast.updown.dto;

import io.swagger.v3.oas.annotations.media.Schema;


@Schema(description = "站点节点DTO")
public class StationNodeDto {
    @Schema(description ="站点ID", name = "站点ID")
    private final String id;

    @Schema(description ="站点名称", name = "站点名称")
    private final String name;

    @Schema(description ="站点类别", name = "站点类别")
    private final String category; // 比如 水电站、水文站等

    public StationNodeDto(String id, String name, String category) {
        this.id = id;
        this.name = name;
        this.category = category;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
}
