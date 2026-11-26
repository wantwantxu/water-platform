package com.bixww.ss.model;
import lombok.Data;

@Data
public class SsRegion {

    private Integer id;

    //类型: 0自然村  1村 2镇 3区
    private String type;
    //名称
    private String name;
    //行政区代码
    private String addvcd;
    //经度
    private String lgtd;
    //纬度
    private String lttd;

    //上一级行政区代码
    private String pAddvcd;

     //人口
    private String people;
      //户数
    private String house;
     //土地面积
    private String land;
     //耕地面积
    private String plough;

}
