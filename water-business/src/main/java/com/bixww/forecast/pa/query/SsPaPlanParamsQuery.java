package com.bixww.forecast.pa.query;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

@ToString
@Data
@Schema(description = "方案参数查询条件")
public class SsPaPlanParamsQuery {
    private Integer id;
    /**
     * 测站编码
     */
    @Schema(description  = "测站编码")
    private String stcd;
    /**
     * 方案ID
     */
    @Schema(description  = "方案Id")
    private String planId;
    /**
     * 流域ID
     */
    @Schema(description  = "流域ID")
    private String basinId;

}
