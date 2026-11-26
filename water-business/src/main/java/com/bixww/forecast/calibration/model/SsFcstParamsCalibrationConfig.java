package com.bixww.forecast.calibration.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("ss_fcst_params_calibration_config")
public class SsFcstParamsCalibrationConfig {

    @TableId(type = IdType.AUTO)
    private Integer id;

    private String schemeName;
    private Integer modelId;
    private String objectsId;
    private String fcstplanId;
    private String resultScore;

    private String startTime;
    private String endTime;
    private String status;

    private String createTime;
    private String updateTime;
}
