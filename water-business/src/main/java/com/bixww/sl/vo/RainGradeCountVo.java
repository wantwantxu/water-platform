package com.bixww.sl.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("降雨级别计数")
public class RainGradeCountVo {

    /**
     * 无雨(0)
     */
    @ApiModelProperty("无雨(0)")
    private Integer g0 = 0;

    /**
     * 小雨(0.1-9.9)
     */
    @ApiModelProperty("小雨(0.1-9.9)")
    private Integer g1 = 0;

    /**
     * 中雨(10-24.9)
     */
    @ApiModelProperty("中雨(10-24.9)")
    private Integer g2 = 0;

    /**
     * 大雨(25-49.9)
     */
    @ApiModelProperty("大雨(25-49.9)")
    private Integer g3 = 0;

    /**
     * 暴雨(50-99.9)
     */
    @ApiModelProperty("暴雨(50-99.9)")
    private Integer g4 = 0;

    /**
     * 大暴雨(100-249.9)
     */
    @ApiModelProperty("大暴雨(100-249.9)")
    private Integer g5 = 0;

    /**
     * 特大暴雨(>250)
     */
    @ApiModelProperty("特大暴雨(>250)")
    private Integer g6 = 0;
}
