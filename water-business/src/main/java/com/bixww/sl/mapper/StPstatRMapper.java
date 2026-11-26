package com.bixww.sl.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.sl.query.StQuery;
import com.bixww.sl.model.StPstatR;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;

import java.util.List;

public interface StPstatRMapper extends BaseMapper<StPstatR> {
    default List<StPstatR> list(StQuery queryParam) {
        String stcd = queryParam.getStcd();
        String startDate = queryParam.getStartDate();
        String endDate = queryParam.getEndDate();
        return selectList(new QueryWrapperX<StPstatR>().eqIfPresent("stcd", stcd).between("tm",startDate, endDate));
    }
}
