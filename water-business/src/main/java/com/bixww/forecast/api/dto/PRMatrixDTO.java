package com.bixww.forecast.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@Schema(description = "雨量-径流关系矩阵 DTO")
public class PRMatrixDTO {

    @Schema(description = "列头，如 [P, Pa=10, Pa=20, ...]")
    private List<String> columns;

    @Schema(description = "矩阵数据，每行是一个Map，例如 {P: 10, Pa=10: 5.6, Pa=20: 8.2}")
    private List<Map<String, Object>> data;
}
