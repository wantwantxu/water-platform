package com.bixww.forecast.calibration.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bixww.forecast.calibration.mapper.SsFcstParamsCalibrationDetailMapper;
import com.bixww.forecast.calibration.model.SsFcstParamsCalibrationDetail;
import com.bixww.forecast.calibration.service.SsFcstParamsCalibrationDetailService;
import com.bixww.xcommon.util.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SsFcstParamsCalibrationDetailServiceImpl
        extends ServiceImpl<SsFcstParamsCalibrationDetailMapper, SsFcstParamsCalibrationDetail>
        implements SsFcstParamsCalibrationDetailService {

    @Override
    public List<SsFcstParamsCalibrationDetail> list(Integer calibrationId) {
        return super.list(new QueryWrapper<SsFcstParamsCalibrationDetail>().eq("calibration_id", calibrationId));
    }

    @Override
    public boolean deleteByCalibrationId(Integer calibrationId) {
        return super.remove(new QueryWrapper<SsFcstParamsCalibrationDetail>().eq("calibration_id", calibrationId));
    }
}
