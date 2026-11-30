package com.bixww.weixin.query;

import com.bixww.xcommon.vo.QueryParam;
import lombok.Data;

import java.util.List;

@Data
public class WxUserStationsQuery extends QueryParam {
    private String userId;
    private String stcd;
    private String[] stcdList;
    private String stnm;
    private String status;
    private String sttp;
    private String addvcd;
    private List<String> sttps;
    private String bsnm;
    private String hnnm;
    private List<String> types;
    private String admauth;
    private String tm;
    private String startDate;
    private String endDate;
    private Integer hour;
    private String waterQualityName;
}
