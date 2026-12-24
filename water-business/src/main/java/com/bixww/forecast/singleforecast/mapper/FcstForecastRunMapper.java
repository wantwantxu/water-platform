package com.bixww.forecast.singleforecast.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.forecast.singleforecast.model.FcstForecastRun;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface FcstForecastRunMapper extends BaseMapper<FcstForecastRun> {

    default List<FcstForecastRun> listRecent(String stcd, String modelKey, int limit) {
        LambdaQueryWrapper<FcstForecastRun> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(FcstForecastRun::getId, FcstForecastRun::getModelKey, FcstForecastRun::getStcd,
                        FcstForecastRun::getUpstreamStcd, FcstForecastRun::getScenarioId,
                        FcstForecastRun::getCalibrationId, FcstForecastRun::getRunType, FcstForecastRun::getStatus,
                        FcstForecastRun::getStartTime, FcstForecastRun::getEndTime, FcstForecastRun::getSummaryJson,
                        FcstForecastRun::getMetricsJson, FcstForecastRun::getDataSource, FcstForecastRun::getCreateTime,
                        FcstForecastRun::getErrorMessage)
                .eq(FcstForecastRun::getStcd, stcd)
                .eq(modelKey != null, FcstForecastRun::getModelKey, modelKey)
                .orderByDesc(FcstForecastRun::getId)
                .last("LIMIT " + Math.max(1, limit));
        return selectList(wrapper);
    }
}
