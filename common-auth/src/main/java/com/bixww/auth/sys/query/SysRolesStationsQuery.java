package com.bixww.auth.sys.query;

import lombok.Data;

import java.util.List;

@Data
public class SysRolesStationsQuery {

    private String id;
    private String name;
    private String roleId;
    private String stcd;
    private String sttp;
    private String stnm;
    private String type;
    private List<String> stcdList;

}
