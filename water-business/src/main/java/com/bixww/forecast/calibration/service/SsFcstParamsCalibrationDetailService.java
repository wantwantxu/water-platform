package com.bixww.forecast.calibration.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bixww.forecast.calibration.model.SsFcstParamsCalibrationDetail;

import java.util.List;


public interface SsFcstParamsCalibrationDetailService extends IService<SsFcstParamsCalibrationDetail> {
    List<SsFcstParamsCalibrationDetail> list(Integer calibrationId);

    boolean deleteByCalibrationId(Integer calibrationId);
}
