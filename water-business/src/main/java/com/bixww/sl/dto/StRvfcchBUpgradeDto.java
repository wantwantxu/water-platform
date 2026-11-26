package com.bixww.sl.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 功能描述: 河道防洪指标Dto(比对应表中多部分参数)
 *
 * @Author: 王辉
 * @Date: 2024-05-14 08:47
 */
@Data
public class StRvfcchBUpgradeDto {

    private String stnm;

    private String stcd;

    /**
     * 左堤高程
     */
    private BigDecimal ldkel;

    /**
     * 右堤高程
     */
    private BigDecimal rdkel;

    /**
     * 警戒水位
     */
    private BigDecimal wrz;

    /**
     * 警戒流量
     */
    private BigDecimal wrq;

    /**
     * 保证水位
     */
    private BigDecimal grz;

    /**
     * 保证流量
     */
    private BigDecimal grq;

    /**
     * 平滩流量
     */
    private BigDecimal flpq;

    /**
     * 实测最高水位
     */
    private BigDecimal obhtz;

    /**
     * 实测最高水位发生时间
     */
    private Date obhtztm;

    /**
     * 调查最高水位
     */
    private BigDecimal ivhz;

    /**
     * 调查最高水位发生时间
     */
    private Date ivhztm;

    /**
     * 实测最大流量
     */
    private BigDecimal obmxq;

    /**
     * 实测最大流量发生时间
     */
    private Date obmxqtm;

    /**
     * 调查最大流量
     */
    private BigDecimal ivmxq;

    /**
     * 调查最大流量发生时间
     */
    private Date ivmxqtm;

    /**
     * 历史最大含沙量
     */
    private BigDecimal hmxs;

    /**
     * 历史最大含沙量出现时间
     */
    private Date hmxstm;

    /**
     * 历史最大断面平均流速
     */
    private BigDecimal hmxavv;

    /**
     * 历史最大断面平均流速出现时间
     */
    private Date hmxavvtm;

    /**
     * 历史最低水位
     */
    private BigDecimal hlz;

    /**
     * 历史最低水位出现时间
     */
    private Date hlztm;

    /**
     * 历史最小流量
     */
    private BigDecimal hmnq;

    /**
     * 历史最小流量出现时间
     */
    private Date hmnqtm;

    /**
     * 高水位告警值
     */
    private BigDecimal taz;

    /**
     * 大流量告警值
     */
    private BigDecimal taq;

    /**
     * 低水位告警值
     */
    private BigDecimal laz;

    /**
     * 小流量告警值
     */
    private BigDecimal laq;

    /**
     * 启动预报水位标准
     */
    private BigDecimal sfz;

    /**
     * 启动预报流量标准
     */
    private BigDecimal sfq;

    /**
     * 时间戳
     */
    private Date moditime;
}
