package com.bixww.forecast.pa.query;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

@ToString
@Data
@Schema(description = "方案查询条件")
public class SsPaPlanQuery {
    private Integer id;

    @Schema(description  = "方案名称")
    private String planName;

    @Schema(description  = "流域ID")
    private String basinId;
}
