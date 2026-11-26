package com.bixww.duty.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;

@TableName("ss_telemetry_station")  // 映射到数据库的表名
public class SsTelemetryStation implements Serializable {

    @TableId(type = IdType.AUTO)  // 自动增长的主键
    private String stcd; // 测站编码

    private String stnm; // 测站名称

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
}