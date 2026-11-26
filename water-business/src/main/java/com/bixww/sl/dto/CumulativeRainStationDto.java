package com.bixww.sl.dto;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 累计雨量按列返回结果 DTO
 * 每行一个站，各小时窗口作为动态列
 * <pre>
 * 示例（传入 hours=[1,3,6]）：
 * {
 *   "stcd": "62301050",
 *   "stnm": "某水文站",
 *   "rainByHour": {"1": 5.2, "3": 12.8, "6": 25.0}
 * }
 * </pre>
 */
public class CumulativeRainStationDto {
    /** 站码 */
    private String stcd;
    /** 站名 */
    private String stnm;
    /** 各小时累计雨量，key=小时数，value=累计雨量（mm） */
    private Map<Integer, Double> rainByHour = new LinkedHashMap<>();

    public CumulativeRainStationDto() {}

    public String getStcd() {
        return stcd;
    }

    public void setStcd(String stcd) {
        this.stcd = stcd;
    }

    public String getStnm() {
        return stnm;
    }

    public void setStnm(String stnm) {
        this.stnm = stnm;
    }

    public Map<Integer, Double> getRainByHour() {
        return rainByHour;
    }

    public void setRainByHour(Map<Integer, Double> rainByHour) {
        this.rainByHour = rainByHour;
    }
}
