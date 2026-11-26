package com.bixww.ss.query;

import lombok.Data;

import java.util.List;

@Data
public class SsFloodDutyUserQuery {
    private Integer id;
    private String tel;
    /**
     *姓名
     */
    private String fullName;
    /**
     *区行政区代码
     */
    private String areaAddvcd;
    /**
     *区行政区名称
     */
    private String areaAddvnm;

    /**
     *镇行政区代码
     */
    private String townAddvcd;
    /**
     *镇行政区名称
     */
    private String townAddvnm;

    /**
     *村行政区代码
     */
    private String villageAddvcd;
    /**
     *村行政区名称
     */
    private String villageAddvnm;

    /**
     *自然村行政区代码
     */
    private String naturalVillageAddvcd;
    /**
     *自然村行政区名称
     */
    private String naturalVillageAddvnm;

    /**
     *职务
     */
    private String job;

    /**
     *单位
     */
    private String unit;

    /**
     *是否在职
     */
    private String isWork;

    private List<String> ids;

    /**
     *标签
     */
    private String groups;
}
