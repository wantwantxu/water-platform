package com.bixww.forecast.pa.query;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

@ToString
@Data
@Schema(description = "接收参数实体类")
public class SsPaValueQuery {
    /**
     * 测站编码
     */
    @Schema(description  = "测站编码")
    private String stcd;
    /**
     * 日期
     */
    @Schema(description  = "日期")
    private String tm;

    /**
     * 方案ID
     */
    @Schema(description  = "方案Id")
    private Integer planId;

    /**
     * 分区ID
     */
    @Schema(description  = "分区ID")
    private Integer partitionId;



}
