package com.bixww.meteo.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("ss_meteo_api_source")
public class MeteoApiSource {

    @TableId("id")
    private String id;

    private String name;

    private String provider;

    private String token;

    @TableField("cron_expr")
    private String cronExpr;

    private String bbox;

    private Integer enabled;

    @TableField("last_status")
    private String lastStatus;
}
