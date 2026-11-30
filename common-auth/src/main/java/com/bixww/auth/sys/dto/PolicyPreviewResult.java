package com.bixww.auth.sys.dto;

import java.util.List;

/**
 * 策略预览结果DTO
 */
public class PolicyPreviewResult {

    /** 匹配的站点总数 */
    private long count;

    /** 匹配的站点列表（限制返回数量） */
    private List<StationItem> stations;

    /** 表达式是否合法 */
    private boolean valid;

    /** 错误信息（表达式不合法时） */
    private String errorMessage;

    public PolicyPreviewResult() {
    }

    public PolicyPreviewResult(long count, List<StationItem> stations, boolean valid, String errorMessage) {
        this.count = count;
        this.stations = stations;
        this.valid = valid;
        this.errorMessage = errorMessage;
    }

    public static PolicyPreviewResult success(long count, List<StationItem> stations) {
        return new PolicyPreviewResult(count, stations, true, null);
    }

    public static PolicyPreviewResult error(String message) {
        return new PolicyPreviewResult(0, null, false, message);
    }

    public long getCount() {
        return count;
    }

    public void setCount(long count) {
        this.count = count;
    }

    public List<StationItem> getStations() {
        return stations;
    }

    public void setStations(List<StationItem> stations) {
        this.stations = stations;
    }

    public boolean isValid() {
        return valid;
    }

    public void setValid(boolean valid) {
        this.valid = valid;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    /**
     * 匹配站点条目
     */
    public static class StationItem {
        /** 测站编码 */
        private String stcd;
        /** 测站名称 */
        private String stnm;
        /** 测站类型 */
        private String sttp;
        /** 流域名称 */
        private String bsnm;
        /** 河流名称 */
        private String rvnm;
        /** 水系名称 */
        private String hnnm;
        /** 经度 */
        private Double lgtd;
        /** 纬度 */
        private Double lttd;

        public StationItem() {
        }

        public StationItem(String stcd, String stnm, String sttp) {
            this.stcd = stcd;
            this.stnm = stnm;
            this.sttp = sttp;
        }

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

        public String getSttp() {
            return sttp;
        }

        public void setSttp(String sttp) {
            this.sttp = sttp;
        }

        public String getBsnm() {
            return bsnm;
        }

        public void setBsnm(String bsnm) {
            this.bsnm = bsnm;
        }

        public String getRvnm() {
            return rvnm;
        }

        public void setRvnm(String rvnm) {
            this.rvnm = rvnm;
        }

        public String getHnnm() {
            return hnnm;
        }

        public void setHnnm(String hnnm) {
            this.hnnm = hnnm;
        }

        public Double getLgtd() {
            return lgtd;
        }

        public void setLgtd(Double lgtd) {
            this.lgtd = lgtd;
        }

        public Double getLttd() {
            return lttd;
        }

        public void setLttd(Double lttd) {
            this.lttd = lttd;
        }
    }
}
