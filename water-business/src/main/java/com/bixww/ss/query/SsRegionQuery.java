package com.bixww.ss.query;


import lombok.Data;

@Data
public class SsRegionQuery {

    private Integer id;

    //类型: 0自然村  1村 2镇 3区
    private String type;
    //名称
    private String name;
    //行政区代码
    private String addvcd;

    //上一级行政区代码
    private String pAddvcd;
}
