package com.bixww.forecast.singleforecast.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.forecast.singleforecast.model.FcstCalibrationDetail;
import org.apache.ibatis.annotations.Mapper;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Mapper
public interface FcstCalibrationDetailMapper extends BaseMapper<FcstCalibrationDetail> {

    default int insertBatch(List<FcstCalibrationDetail> list) {
        int count = 0;
        for (FcstCalibrationDetail detail : list) {
            if (detail.getIsFixed() == null) {
                detail.setIsFixed(0);
            }
            count += insert(detail);
        }
        return count;
    }

    default List<Map<String, Object>> listParamsByCalibrationId(long calibrationId) {
        List<FcstCalibrationDetail> details = selectList(new LambdaQueryWrapper<FcstCalibrationDetail>()
                .select(FcstCalibrationDetail::getParamName, FcstCalibrationDetail::getParamValue,
                        FcstCalibrationDetail::getValueMin, FcstCalibrationDetail::getValueMax)
                .eq(FcstCalibrationDetail::getCalibrationId, calibrationId)
                .orderByAsc(FcstCalibrationDetail::getId));
        List<Map<String, Object>> rows = new ArrayList<>(details.size());
        for (FcstCalibrationDetail detail : details) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("name", detail.getParamName());
            row.put("value", detail.getParamValue());
            row.put("min", detail.getValueMin());
            row.put("max", detail.getValueMax());
            rows.add(row);
        }
        return rows;
    }
}
