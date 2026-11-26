package com.bixww.ss.query;

import lombok.Data;

@Data
public class SsStationPushConfigQuery {
    private long id;
    private String stnm;
    private String stcd;
    private String userName;
    private String phone;
    private String type;

}
