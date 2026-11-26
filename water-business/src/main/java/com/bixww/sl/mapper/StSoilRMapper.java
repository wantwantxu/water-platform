package com.bixww.sl.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.sl.model.StSoilR;
import com.bixww.sl.query.StSoilRQuery;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;

import java.util.List;

public interface StSoilRMapper extends BaseMapper<StSoilR> {
    default List<StSoilR> list(StSoilRQuery queryParam) {
        String startDate = queryParam.getStartDate();
        String endDate = queryParam.getEndDate();
        String stcd = queryParam.getStcd();
        return selectList(new QueryWrapperX<StSoilR>().eqIfPresent("stcd",stcd).between("tm",startDate, endDate));
    }

    default List<StSoilR> list(String stcd) {
        return selectList(new QueryWrapperX<StSoilR>().eqIfPresent("stcd",stcd));
    }
}
