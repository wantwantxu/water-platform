package com.bixww.sl.dto;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 最新水文监测数据 DTO
 * 汇总了测站基础信息、河道实时水情及水库实时水情
 */
@Data
public class LatestRsvrDto implements Serializable {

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
     * 库水位
     */
    private BigDecimal rz;

    /** * 流量/入库流量
     * 河道映射 q, 水库映射 inq
     */
    private BigDecimal q;

    // --- 水库特有监测数据 (来自 st_rsvr_r) ---

    private BigDecimal w;     // 蓄水量/库容
    private BigDecimal otq;   // 出库流量

    private String wptn;
    private BigDecimal fsltdz;
    private BigDecimal dsflz;
    private BigDecimal ckflz;
    /** 0 无数据，1 蓝正常，2 黄接近，3 橙超汛限/设计，4 红超校核 */
    private Integer alarmLevel;
    private String alarmName;
}