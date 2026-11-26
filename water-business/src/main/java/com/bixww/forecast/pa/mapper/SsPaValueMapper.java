package com.bixww.forecast.pa.mapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.forecast.pa.model.SsPaValue;
import com.bixww.forecast.pa.query.SsPaValueQuery;

import java.util.List;

public interface SsPaValueMapper extends BaseMapper<SsPaValue> {

    default List<SsPaValue> list(SsPaValueQuery query){
        QueryWrapper queryWrapper = new QueryWrapper<SsPaValue>();

        return selectList(queryWrapper);
    }
}
