package com.bixww.ss.query;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.ToString;

@ToString
@Data
@ApiModel(value = "接收参数实体类", description = "接收参数信息描述")
public class SsPaQuery {
    private Integer id;
    /**
     * 测站编码
     */
    @ApiModelProperty(value = "测站编码")
    private String stcd;
    /**
     * 测站名称
     */
    @ApiModelProperty(value = "测站名称")
    private String stnm;
    /**
     * 日期
     */
    @ApiModelProperty(value = "日期")
    private String tm;

    /**
     * 方案ID
     */
    @ApiModelProperty(value = "方案Id")
    private String projectId;

    /**
     * 方案名称
     */
    @ApiModelProperty(value = "方案名称")
    private String projectNmae;

    /**
     * 流域id
     */
    @ApiModelProperty(value = "流域id")
    private String bsnmId;

    /**
     * 开始时间
     */
    @ApiModelProperty(value = "开始时间")
    private String startDate;
    /**
     * 结束时间
     */
    @ApiModelProperty(value = "结束时间")
    private String endDate;


}
