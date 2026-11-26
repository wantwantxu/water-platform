package com.bixww.forecast.calibration.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bixww.forecast.calibration.dto.ParamsCalibrationConfigDTO;
import com.bixww.forecast.calibration.model.SsFcstParamsCalibrationConfig;

import java.util.List;

public interface SsFcstParamsCalibrationConfigService extends IService<SsFcstParamsCalibrationConfig> {
    boolean save(ParamsCalibrationConfigDTO dto);
    boolean update(ParamsCalibrationConfigDTO dto);
    List<ParamsCalibrationConfigDTO> listAll();
}
