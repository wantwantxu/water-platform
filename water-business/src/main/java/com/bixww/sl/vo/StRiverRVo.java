package com.bixww.sl.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;


/**
 * 河道水情视图对象 ST_RIVER_R
 *
 * @author kinghackers
 * @date 2022-04-10
 */
@Data
@ApiModel("河道水情视图对象")
@ExcelIgnoreUnannotated
public class StRiverRVo {

    private static final long serialVersionUID = 1L;

    /**
     * 测站编码
     */
    @ExcelProperty(value = "测站编码")
    @ApiModelProperty("测站编码")
    private String stcd;

    /**
     * 时间
     */
    @ExcelProperty(value = "时间")
    @ApiModelProperty("时间")
    private Date tm;

    /**
     * 水位(m)
     */
    @ExcelProperty(value = "水位(m)")
    @ApiModelProperty("水位(m)")
    private Double z;

    /**
     * 流量(m3/s)
     */
    @ExcelProperty(value = "流量(m3/s)")
    @ApiModelProperty("流量(m3/s)")
    private Double q;

    /**
     * 断面过水面积(m2)
     */
    @ExcelProperty(value = "断面过水面积(m2)")
    @ApiModelProperty("断面过水面积(m2)")
    private Double xsa;

    /**
     * 断面平均流速(m/s)
     */
    @ExcelProperty(value = "断面平均流速(m/s)")
    @ApiModelProperty("断面平均流速(m/s)")
    private Double xsavv;

    /**
     * 断面最大流速(m/s)
     */
    @ExcelProperty(value = "断面最大流速(m/s)")
    @ApiModelProperty("断面最大流速(m/s)")
    private Double xsmxv;

    /**
     * 河水特征码
     */
    @ExcelProperty(value = "河水特征码")
    @ApiModelProperty("河水特征码")
    private String flwchrcd;

    /**
     * 水势
     */
    @ExcelProperty(value = "水势")
    @ApiModelProperty("水势")
    private String wptn;

    /**
     * 测流方法
     */
    @ExcelProperty(value = "测流方法")
    @ApiModelProperty("测流方法")
    private String msqmt;

    /**
     * 测积方法
     */
    @ExcelProperty(value = "测积方法")
    @ApiModelProperty("测积方法")
    private String msamt;

    /**
     * 测速方法
     */
    @ExcelProperty(value = "测速方法")
    @ApiModelProperty("测速方法")
    private String msvmt;

    @ExcelProperty(value = "测站名称")
    @ApiModelProperty("测站名称")
    private String stnm;

    /**
     * 经度
     */
    @ExcelProperty(value = "经度")
    @ApiModelProperty("经度")
    private Double lgtd;

    /**
     * 纬度
     */
    @ExcelProperty(value = "纬度")
    @ApiModelProperty("纬度")
    private Double lttd;


}
