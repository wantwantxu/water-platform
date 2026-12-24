package com.bixww.forecast.singleforecast.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.forecast.singleforecast.model.FcstCalibrationConfig;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface FcstCalibrationConfigMapper extends BaseMapper<FcstCalibrationConfig> {

    default List<FcstCalibrationConfig> listByStation(String stcd, String modelKey) {
        return selectList(new LambdaQueryWrapper<FcstCalibrationConfig>()
                .eq(FcstCalibrationConfig::getStcd, stcd)
                .eq(modelKey != null, FcstCalibrationConfig::getModelKey, modelKey)
                .orderByDesc(FcstCalibrationConfig::getId)
                .last("LIMIT 50"));
    }

    default FcstCalibrationConfig selectLatestUpdownCalibration(String stcd, String upstreamStcd) {
        List<FcstCalibrationConfig> list = selectList(new LambdaQueryWrapper<FcstCalibrationConfig>()
                .eq(FcstCalibrationConfig::getModelKey, "updown")
                .eq(FcstCalibrationConfig::getStatus, "SUCCESS")
                .eq(FcstCalibrationConfig::getStcd, stcd)
                .eq(FcstCalibrationConfig::getUpstreamStcd, upstreamStcd)
                .orderByDesc(FcstCalibrationConfig::getId)
                .last("LIMIT 1"));
        return list.isEmpty() ? null : list.get(0);
    }

    default int updateUpdownCoefficients(long id, int lagHours, double a, double b) {
        return update(null, new LambdaUpdateWrapper<FcstCalibrationConfig>()
                .eq(FcstCalibrationConfig::getId, id)
                .set(FcstCalibrationConfig::getLagHours, lagHours)
                .set(FcstCalibrationConfig::getCoefficientA, a)
                .set(FcstCalibrationConfig::getCoefficientB, b));
    }

    default int updateSuccess(FcstCalibrationConfig config) {
        config.setStatus("SUCCESS");
        return updateById(config);
    }

    default int updateFailure(long id, String errorMessage, String updateTime) {
        return update(null, new LambdaUpdateWrapper<FcstCalibrationConfig>()
                .eq(FcstCalibrationConfig::getId, id)
                .set(FcstCalibrationConfig::getStatus, "FAILED")
                .set(FcstCalibrationConfig::getErrorMessage, errorMessage)
                .set(FcstCalibrationConfig::getUpdateTime, updateTime));
    }

    default int updateRunId(long id, long runId) {
        return update(null, new LambdaUpdateWrapper<FcstCalibrationConfig>()
                .eq(FcstCalibrationConfig::getId, id)
                .set(FcstCalibrationConfig::getRunId, runId));
    }
}
