package com.bixww.sl.dto;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 混合水情监测数据 DTO
 * 汇总了河道(River)与水库(Reservoir)的最新监测信息，使用sourceType区分是河道还是水库
 */
@Data
public class MixedWaterLevelDto implements Serializable {

    private static final long serialVersionUID = 1L;

    // --- 站点基础信息 (来自 st_stbprp_b) ---
    
    /** 测站编码 */
    private String stcd;

    /** 测站名称 */
    private String stnm;

    /** 站别 (如: RR 水库, ZZ 河道, DD 闸坝等) */
    private String sttp;

    /** 河流名称 */
    private String rvnm;

    /** 经度 */
    private BigDecimal lgtd;

    /** 纬度 */
    private BigDecimal lttd;

    /** 行政区划代码 */
    private String phcd;

    // --- 动态监测数据 (来自 st_river_r 或 st_rsvr_r) ---

    /** 监测时间 (最新的采样时间) */
    private LocalDateTime tm;

    /** * 水位 (River: z, Reservoir: rz) 
     * 在 SQL 中已统一别名为 z
     */
    private BigDecimal z;

    /** * 流量 (River: q, Reservoir: inq) 
     * 在 SQL 中已统一别名为 q
     */
    private BigDecimal q;

    /** * 数据类型标识符 
     * 用于区分是 'river'(河道) 还是 'reservoir'(水库)
     */
    private String sourceType;

    /** 水势：4 落、5 涨、6 平 */
    private String wptn;

    private BigDecimal wrz;
    private BigDecimal grz;
    private BigDecimal fsltdz;
    private BigDecimal dsflz;
    private BigDecimal ckflz;

    /** 0 无数据，1 蓝正常，2 黄接近，3 橙超警，4 红超保 */
    private Integer alarmLevel;
    private String alarmName;
}