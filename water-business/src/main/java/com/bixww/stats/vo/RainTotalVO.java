package com.bixww.stats.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.io.Serializable;

/**
 * 站点累计降雨量显示对象
 */
public class RainTotalVO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 测站编码 (对应数据库 stcd)
     */
    private String stcd;

    /**
     * 累计降雨量 (单位: mm)
     */
    private BigDecimal totalDrp;

    /**
     * 无参构造
     */
    public RainTotalVO() {}

    /**
     * 全参构造，方便 Stream 流转换
     */
    public RainTotalVO(String stcd, BigDecimal totalDrp) {
        this.stcd = stcd;
        this.totalDrp = totalDrp;
    }

    public String getStcd() {
        return stcd;
    }

    public void setStcd(String stcd) {
        this.stcd = stcd;
    }

    public BigDecimal getTotalDrp() {
        return totalDrp;
    }

    public void setTotalDrp(BigDecimal totalDrp) {
        this.totalDrp = totalDrp;
    }
}