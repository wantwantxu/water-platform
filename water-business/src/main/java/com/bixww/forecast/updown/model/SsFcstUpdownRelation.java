package com.bixww.forecast.updown.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;

import lombok.Data;

/** 上下游关系配置 - 与 RelationCalibrator 字段严格匹配 */
@Data
@TableName("ss_fcst_updown_relation")
@Schema(description = "上下游关系配置模型")
public class SsFcstUpdownRelation {

    @TableId(type = IdType.AUTO)
    @Schema(description ="主键ID", name = "ID")
    private Long id;

    /** 上游站码 */
    @TableField("up_stcd")
    @Schema(description ="上游站点编码", name = "上游站码")
    private String upStcd;

    /** 下游站码 */
    @TableField("down_stcd")
    @Schema(description ="下游站点编码", name = "下游站码")
    private String downStcd;

    /** 要素类型：Q 或 Z —— 注意：这里用 elementType（不是 elemType） */
    @TableField("element_type")
    @Schema(description ="要素类型", name = "要素类型")
    private String elementType;

    /** 滞时（分钟） */
    @TableField("lag_minutes")
    @Schema(description ="滞时", name = "滞时")
    private Integer lagMinutes;

    /** 滞时最小值（分钟）,; */
    @Schema(description ="滞时最小值", name = "滞时最小值")
    private Integer lagMin;

    /** 滞时最大值（分钟）,; */
    @Schema(description ="滞时最大值", name = "滞时最大值")
    private Integer lagMax;

    /** 模型类型：LINEAR / QUAD */
    @TableField("model_type")
    @Schema(description ="模型类型", name = "模型类型")
    private String modelType;

    /** 参数 */
    @TableField("a")
    @Schema(description ="参数a", name = "参数a")
    private Double a;

    @TableField("b")
    @Schema(description ="参数b", name = "参数b")
    private Double b;

    @TableField("c")
    @Schema(description ="参数c", name = "参数c")
    private Double c; // 线性可为 null

    /** 评估指标 */
    @TableField("r2")
    @Schema(description ="决定系数", name = "R2")
    private Double r2;

    @TableField("corr")
    @Schema(description ="相关系数", name = "相关系数")
    private Double corr;

    @Schema(description ="NSE系数", name = "Nash-Sutcliffe效率系数")
    private Double nse;

    @Schema(description ="评分", name = "评分")
    private Double score;

    /** 备注（可选） */
    @TableField("comments")
    @Schema(description ="备注", name = "备注")
    private String comments;
}
