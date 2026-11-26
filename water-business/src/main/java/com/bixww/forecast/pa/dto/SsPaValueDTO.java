package com.bixww.forecast.pa.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

 /**
 * 计算后的前期影响雨量结果;ss_pa_value数据表的DTO对象
 * @author : http://www.yonsum.com
 * @date : 2025-11-5
 */
@Schema(description = "计算后的前期影响雨量结果")
public class SsPaValueDTO implements Serializable,Cloneable{
    @Schema(description = ";")
    private Integer id ;
    @Schema(description = "测站编码")
    private String stcd ;
    @Schema(description = "测站名称")
    private String stnm ;
    @Schema(description = "所属流域")
    private String objectsId ;
    @Schema(description = "流域名称")
    private String objectsName ;
    @Schema(description = "计算时间（如每日08:00）")
    private String calcTime ;
    @Schema(description = "计算得到的Pa值(mm)")
    private BigDecimal paValue ;
    @Schema(description = "计算Pa时的前期天数")
    private int periodDays ;
    @Schema(description = "衰减系数K")
    private Double decayFactor ;
    @Schema(description = "来源：auto计算 / manual导入")
    private String sourceType ;
    @Schema(description = "当期（暴雨前期）降雨量(mm)")
    private Double rainfall ;
    @Schema(description = "前期累计雨量(ΣPi)")
    private Double totalRainfall ;
    @Schema(description = "计算粒度如 daily/hourly")
    private String calcGranularity ;
    @Schema(description = ";")
    private Date createTime ;

    /** ; */
    public Integer getId(){
        return this.id;
    }
    /** ; */
    public void setId(Integer id){
        this.id=id;
    }
    /** 测站编码 */
    public String getStcd(){
        return this.stcd;
    }
    /** 测站编码 */
    public void setStcd(String stcd){
        this.stcd=stcd;
    }
    /** 测站名称 */
    public String getStnm(){
        return this.stnm;
    }
    /** 测站名称 */
    public void setStnm(String stnm){
        this.stnm=stnm;
    }
    /** 所属流域 */
    public String getObjectsId(){
        return this.objectsId;
    }
    /** 所属流域 */
    public void setObjectsId(String objectsId){
        this.objectsId=objectsId;
    }
    /** 流域名称 */
    public String getObjectsName(){
        return this.objectsName;
    }
    /** 流域名称 */
    public void setObjectsName(String objectsName){
        this.objectsName=objectsName;
    }
    /** 计算时间（如每日08:00） */
    public String getCalcTime(){
        return this.calcTime;
    }
    /** 计算时间（如每日08:00） */
    public void setCalcTime(String calcTime){
        this.calcTime=calcTime;
    }
    /** 计算得到的Pa值(mm) */
    public BigDecimal getPaValue(){
        return this.paValue;
    }
    /** 计算得到的Pa值(mm) */
    public void setPaValue(BigDecimal paValue){
        this.paValue=paValue;
    }
    /** 计算Pa时的前期天数 */
    public int getPeriodDays(){
        return this.periodDays;
    }
    /** 计算Pa时的前期天数 */
    public void setPeriodDays(int periodDays){
        this.periodDays=periodDays;
    }
    /** 衰减系数K */
    public Double getDecayFactor(){
        return this.decayFactor;
    }
    /** 衰减系数K */
    public void setDecayFactor(Double decayFactor){
        this.decayFactor=decayFactor;
    }
    /** 来源：auto计算 / manual导入 */
    public String getSourceType(){
        return this.sourceType;
    }
    /** 来源：auto计算 / manual导入 */
    public void setSourceType(String sourceType){
        this.sourceType=sourceType;
    }
    /** 当期（暴雨前期）降雨量(mm) */
    public Double getRainfall(){
        return this.rainfall;
    }
    /** 当期（暴雨前期）降雨量(mm) */
    public void setRainfall(Double rainfall){
        this.rainfall=rainfall;
    }
    /** 前期累计雨量(ΣPi) */
    public Double getTotalRainfall(){
        return this.totalRainfall;
    }
    /** 前期累计雨量(ΣPi) */
    public void setTotalRainfall(Double totalRainfall){
        this.totalRainfall=totalRainfall;
    }
    /** 计算粒度如 daily/hourly */
    public String getCalcGranularity(){
        return this.calcGranularity;
    }
    /** 计算粒度如 daily/hourly */
    public void setCalcGranularity(String calcGranularity){
        this.calcGranularity=calcGranularity;
    }
    /** ; */
    public Date getCreateTime(){
        return this.createTime;
    }
    /** ; */
    public void setCreateTime(Date createTime){
        this.createTime=createTime;
    }
}