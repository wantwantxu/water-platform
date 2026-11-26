package com.bixww.forecast.cascade.dto;

import lombok.Data;

@Data
public class CascadeResultDTO {

    private String objectsId;

    private String tm;

    private Double z;

    private Double q;

    /** 所采用的演算模型（MUSKINGUM / WATER_BALANCE / ROOT） */
    private String modelType;

    /** 水位计算备注（正常时为空；异常时描述原因） */
    private String remark;
}
