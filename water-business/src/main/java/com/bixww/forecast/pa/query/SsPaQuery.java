package com.bixww.forecast.pa.query;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

@ToString
@Data
@Schema(description = "接收参数实体类")
public class SsPaQuery {
    private Integer id;
    /**
     * 测站编码
     */
    @Schema(description  = "测站编码")
    private String stcd;
    /**
     * 测站名称
     */
    @Schema(description  = "测站名称")
    private String stnm;
    /**
     * 日期
     */
    @Schema(description  = "日期")
    private String tm;

    /**
     * 方案ID
     */
    @Schema(description  = "方案Id")
    private String projectId;

    /**
     * 方案名称
     */
    @Schema(description  = "方案名称")
    private String projectNmae;

    /**
     * 流域id
     */
    @Schema(description  = "流域id")
    private String bsnmId;

    /**
     * 开始时间
     */
    @Schema(description  = "开始时间")
    private String startDate;
    /**
     * 结束时间
     */
    @Schema(description  = "结束时间")
    private String endDate;


}
