package com.bixww.duty.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.duty.model.SsTelemetryStation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SsTelemetryStationMapper extends BaseMapper<SsTelemetryStation> {

    @DS("telemetry")
    @Select("SELECT * FROM ss_telemetry_station " +
            "WHERE stcd LIKE CONCAT('%', #{keyword}, '%') " +
            "   OR stnm LIKE CONCAT('%', #{keyword}, '%')")
    public List<SsTelemetryStation> search(String keyword);
}
