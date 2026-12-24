package com.bixww.meteo.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("ss_meteo_nc_rule")
public class MeteoNcRule {

    @TableId("id")
    private String id;

    private Integer enabled;

    @TableField("base_path")
    private String basePath;

    @TableField("sub_path")
    private String subPath;

    @TableField("file_regex")
    private String fileRegex;

    @TableField("var_name")
    private String varName;

    @TableField("time_dim")
    private String timeDim;

    private String crs;

    private String resample;
}
