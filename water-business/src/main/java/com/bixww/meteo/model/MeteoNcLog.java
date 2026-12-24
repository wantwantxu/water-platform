package com.bixww.meteo.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("ss_meteo_nc_log")
public class MeteoNcLog {

    @TableField("file_name")
    private String fileName;

    /** 库表字段为 VARCHAR */
    @TableField("grid_count")
    private String gridCount;

    private Integer status;

    private String message;

    @TableField("data_time")
    private LocalDateTime dataTime;
}
