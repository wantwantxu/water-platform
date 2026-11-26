package com.bixww.forecast.objects.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;


import java.io.Serializable;

/**
 * 预报方案表;
 *
 * @date : 2025-3-25
 */
@Schema(description = "预报方案表")
@TableName("SS_FCST_PLAN")
public class SsFcstPlan implements Serializable, Cloneable {
    /**
     * ID
     */
    @Schema(description ="ID")
    @TableId(type = IdType.AUTO)
    private Integer id;
    /**
     * 方案名称
     */
    @Schema(description ="方案名称")
    private String name;
    /**
     * 预报对象ID
     */
    @Schema(description ="预报对象ID")
    private String objectsId;
    /**
     * 预报对象ID
     */
    @Schema(description ="预报对象ID")
    private Integer modelId;

    /**
     * ID
     */
    public Integer getId() {
        return this.id;
    }

    /**
     * ID
     */
    public void setId(Integer id) {
        this.id = id;
    }

    /**
     * 方案名称
     */
    public String getName() {
        return this.name;
    }

    /**
     * 方案名称
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 预报对象ID
     */
    public String getObjectsId() {
        return this.objectsId;
    }

    /**
     * 预报对象ID
     */
    public void setObjectsId(String objectsId) {
        this.objectsId = objectsId;
    }

    public Integer getModelId() {
        return modelId;
    }
    public void setModelId(Integer modelId) {
        this.modelId = modelId;
    }
}