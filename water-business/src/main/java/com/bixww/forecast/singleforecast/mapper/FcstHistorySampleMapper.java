package com.bixww.forecast.singleforecast.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.forecast.singleforecast.model.FcstHistorySample;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface FcstHistorySampleMapper extends BaseMapper<FcstHistorySample> {

    default List<Map<String, Object>> listSampleRainFlow(String stcd, LocalDateTime start, LocalDateTime end) {
        QueryWrapper<FcstHistorySample> wrapper = new QueryWrapper<FcstHistorySample>()
                .select("tm", "rainfall", "q", "z")
                .eq("stcd", stcd)
                .ge("tm", start)
                .lt("tm", end)
                .isNotNull("rainfall")
                .isNotNull("q")
                .orderByAsc("tm");
        return selectMaps(wrapper);
    }

    default List<Map<String, Object>> listSampleFlow(String stcd, LocalDateTime start, LocalDateTime end) {
        QueryWrapper<FcstHistorySample> wrapper = new QueryWrapper<FcstHistorySample>()
                .select("tm", "q")
                .eq("stcd", stcd)
                .ge("tm", start)
                .lt("tm", end)
                .isNotNull("q")
                .orderByAsc("tm");
        return selectMaps(wrapper);
    }
}
