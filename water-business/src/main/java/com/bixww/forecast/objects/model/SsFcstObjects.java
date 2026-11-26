package com.bixww.forecast.objects.model;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;

import org.springframework.data.annotation.Id;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 预报对象表;undefined
 * @author : http://www.chiner.pro
 * @date : 2025-3-25
 */
@Schema(description = "预报对象表")
@TableName("SS_FCST_OBJECTS")
public class SsFcstObjects implements Serializable,Cloneable{
    /** ID */
    @Id
    @Schema(description ="ID")
    private String id ;
    /** 名称 */
    @Schema(description ="名称")
    private String name ;
    /** 类型 */
    @Schema(description ="类型")
    private String type ;
    private Double area;

    /** ID */
    public String getId(){
        return this.id;
    }
    /** ID */
    public void setId(String id){
        this.id=id;
    }
    /** 名称 */
    public String getName(){
        return this.name;
    }
    /** 名称 */
    public void setName(String name){
        this.name=name;
    }
    /** 类型 */
    public String getType(){
        return this.type;
    }
    /** 类型 */
    public void setType(String type){
        this.type=type;
    }

    public Double getArea() {
        return area;
    }

    public void setArea(Double area) {
        this.area = area;
    }
}