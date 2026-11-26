package com.bixww.sl.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 最新水文监测数据 DTO
 */
@Data
public class LatestRiverDto implements Serializable {

    private static final long serialVersionUID = 1L;

    // --- 测站基础信息 (来自 st_stbprp_b) ---
    
    private String stcd;      // 测站编码
    private String stnm;      // 测站名称
    private String sttp;      // 站别 (RR-水库, ZZ-河道, DD-闸坝等)
    private String rvnm;      // 河流名称
    private BigDecimal lgtd;  // 经度
    private BigDecimal lttd;  // 纬度
    private String phcd;      // 行政区划代码

    // --- 公共监测数据 ---

    private LocalDateTime tm; // 采样时间 (最新时间)
    
    /**
     * 水位/库水位
     */
    private BigDecimal z;

    /**
     * 流量/入库流量
     */
    private BigDecimal q;

    private String wptn;
    private BigDecimal wrz;
    private BigDecimal grz;
    /** 0 无数据，1 蓝正常，2 黄接近，3 橙超警，4 红超保 */
    private Integer alarmLevel;
    private String alarmName;
}