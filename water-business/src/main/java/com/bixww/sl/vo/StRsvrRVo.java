package com.bixww.sl.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;


/**
 * 水库水情视图对象 ST_RSVR_R
 *
 * @author kinghackers
 * @date 2022-04-10
 */
@Data
@ApiModel("水库水情视图对象")
@ExcelIgnoreUnannotated
public class StRsvrRVo {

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
     * 库上水位(m)
     */
    @ExcelProperty(value = "库上水位(m)")
    @ApiModelProperty("库上水位(m)")
    private Double rz;

    /**
     * 入库流量(m3/s)
     */
    @ExcelProperty(value = "入库流量(m3/s)")
    @ApiModelProperty("入库流量(m3/s)")
    private Double inq;

    /**
     * 蓄水量(百万立方米)
     */
    @ExcelProperty(value = "蓄水量(百万立方米)")
    @ApiModelProperty("蓄水量(百万立方米)")
    private Double w;

    /**
     * 库下水位(m)
     */
    @ExcelProperty(value = "库下水位(m)")
    @ApiModelProperty("库下水位(m)")
    private Double blrz;

    /**
     * 出库流量(m3/s)
     */
    @ExcelProperty(value = "出库流量(m3/s)")
    @ApiModelProperty("出库流量(m3/s)")
    private Double otq;

    /**
     * 库水特征码
     */
    @ExcelProperty(value = "库水特征码")
    @ApiModelProperty("库水特征码")
    private String rwchrcd;

    /**
     * 库水水势
     */
    @ExcelProperty(value = "库水水势")
    @ApiModelProperty("库水水势")
    private String rwptn;

    /**
     * 入流时段长
     */
    @ExcelProperty(value = "入流时段长")
    @ApiModelProperty("入流时段长")
    private Double inqdr;

    /**
     * 测流方法
     */
    @ExcelProperty(value = "测流方法")
    @ApiModelProperty("测流方法")
    private String msqmt;


}
