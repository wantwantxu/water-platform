package com.bixww.forecast.giuh.query;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 地貌单位线径流计算参数
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LandformRunoffQuery implements Serializable {

    /**
     * 流域/对象ID
     */
    private String objectsId;

    /**
     * 时间步长（分钟），支持 15 / 30 / 60
     */
    private Integer stepMinutes;

    /**
     * 初损（mm）
     */
    private Double initialLoss;
    private String stm;
    private String etm;
}
