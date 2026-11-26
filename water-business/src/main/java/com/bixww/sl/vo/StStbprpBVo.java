package com.bixww.sl.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;


/**
 * 测站信息视图对象 ST_STBPRP_B
 *
 * @author kinghackers
 * @date 2022-04-10
 */
@Data
@ApiModel("测站信息视图对象")
@ExcelIgnoreUnannotated
public class StStbprpBVo {

    private static final long serialVersionUID = 1L;

    /**
     *
     */
    @ExcelProperty(value = "")
    @ApiModelProperty("")
    private String stcd;

    /**
     *
     */
    @ExcelProperty(value = "")
    @ApiModelProperty("")
    private String stnm;

    /**
     *
     */
    @ExcelProperty(value = "")
    @ApiModelProperty("")
    private String rvnm;

    /**
     *
     */
    @ExcelProperty(value = "")
    @ApiModelProperty("")
    private String hnnm;

    /**
     *
     */
    @ExcelProperty(value = "")
    @ApiModelProperty("")
    private String bsnm;

    /**
     *
     */
    @ExcelProperty(value = "")
    @ApiModelProperty("")
    private Double lgtd;

    /**
     *
     */
    @ExcelProperty(value = "")
    @ApiModelProperty("")
    private Double lttd;

    /**
     *
     */
    @ExcelProperty(value = "")
    @ApiModelProperty("")
    private String stlc;

    /**
     *
     */
    @ExcelProperty(value = "")
    @ApiModelProperty("")
    private String addvcd;

    /**
     *
     */
    @ExcelProperty(value = "")
    @ApiModelProperty("")
    private String dtmnm;

    /**
     *
     */
    @ExcelProperty(value = "")
    @ApiModelProperty("")
    private Double dtmel;

    /**
     *
     */
    @ExcelProperty(value = "")
    @ApiModelProperty("")
    private Double dtpr;

    /**
     *
     */
    @ExcelProperty(value = "")
    @ApiModelProperty("")
    private String sttp;

    /**
     *
     */
    @ExcelProperty(value = "")
    @ApiModelProperty("")
    private String frgrd;

    /**
     *
     */
    @ExcelProperty(value = "")
    @ApiModelProperty("")
    private String esstym;

    /**
     *
     */
    @ExcelProperty(value = "")
    @ApiModelProperty("")
    private String bgfrym;

    /**
     *
     */
    @ExcelProperty(value = "")
    @ApiModelProperty("")
    private String atcunit;

    /**
     *
     */
    @ExcelProperty(value = "")
    @ApiModelProperty("")
    private String admauth;

    /**
     *
     */
    @ExcelProperty(value = "")
    @ApiModelProperty("")
    private String locality;

    /**
     *
     */
    @ExcelProperty(value = "")
    @ApiModelProperty("")
    private String stbk;

    /**
     *
     */
    @ExcelProperty(value = "")
    @ApiModelProperty("")
    private Long stazt;

    /**
     *
     */
    @ExcelProperty(value = "")
    @ApiModelProperty("")
    private Double dstrvm;

    /**
     *
     */
    @ExcelProperty(value = "")
    @ApiModelProperty("")
    private Long drna;

    /**
     *
     */
    @ExcelProperty(value = "")
    @ApiModelProperty("")
    private String phcd;

    /**
     *
     */
    @ExcelProperty(value = "")
    @ApiModelProperty("")
    private String usfl;

    /**
     *
     */
    @ExcelProperty(value = "")
    @ApiModelProperty("")
    private String comments;

    /**
     *
     */
    @ExcelProperty(value = "")
    @ApiModelProperty("")
    private Date moditime;


}
