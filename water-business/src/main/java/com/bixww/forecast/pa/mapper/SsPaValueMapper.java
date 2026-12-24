package com.bixww.forecast.pa.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.forecast.pa.model.SsPaValue;
import com.bixww.forecast.pa.query.SsPaValueQuery;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Mapper
public interface SsPaValueMapper extends BaseMapper<SsPaValue> {

    default List<SsPaValue> list(SsPaValueQuery query) {
        QueryWrapper<SsPaValue> queryWrapper = new QueryWrapper<>();
        return selectList(queryWrapper);
    }

    default List<LocalDate> selectExistCalcDates(List<LocalDate> dateList) {
        if (dateList == null || dateList.isEmpty()) {
            return Collections.emptyList();
        }
        List<Object> values = selectObjs(new QueryWrapper<SsPaValue>()
                .select("DISTINCT calc_time")
                .in("calc_time", dateList));
        List<LocalDate> dates = new ArrayList<>(values.size());
        for (Object value : values) {
            if (value == null) {
                continue;
            }
            if (value instanceof LocalDate) {
                dates.add((LocalDate) value);
            } else if (value instanceof java.sql.Date) {
                dates.add(((java.sql.Date) value).toLocalDate());
            } else {
                String text = String.valueOf(value).trim();
                if (text.length() >= 10) {
                    dates.add(LocalDate.parse(text.substring(0, 10)));
                }
            }
        }
        return dates;
    }
}
