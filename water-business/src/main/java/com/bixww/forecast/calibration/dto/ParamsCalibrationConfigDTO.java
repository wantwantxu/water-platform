package com.bixww.forecast.calibration.dto;

import lombok.Data;
import java.util.List;

@Data
public class ParamsCalibrationConfigDTO {
    private Integer id;              // 方案ID（新增时可为空）
    private String schemeName;          // 方案名称
    private Integer modelId;           // 模型ID
    private String objectsId;             // 流域ID
    private String fcstplanId;    // 预报方案ID
    private String startTime;             // 时间范围开始
    private String endTime;               // 时间范围结束
    private List<ParameterDTO> paramConfig;  // 参数配置列表
}
