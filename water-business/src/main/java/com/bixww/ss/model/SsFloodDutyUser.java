package com.bixww.ss.model;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.util.Date;

@Data
public class SsFloodDutyUser {
    @TableId(value ="id",type= IdType.AUTO)
    private Integer id;
    /**
     * 电话
     */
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


    //创建时间
    private Date createDate;

    //修改时间
    private Date updateDate;


    /**
     * openId
     */
    private String openId;

    private String groups;

    private String inside;





}
