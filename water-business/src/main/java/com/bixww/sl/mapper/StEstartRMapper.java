package com.bixww.sl.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.sl.model.StDayevR;
import com.bixww.sl.model.StEstatR;
import com.bixww.sl.query.StQuery;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import com.bixww.xcommon.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public interface StEstartRMapper extends BaseMapper<StEstatR> {


    default List<StEstatR> list(StQuery stQuery){
        QueryWrapperX<StEstatR> queryWrapperX = new QueryWrapperX<>();
        if (StringUtils.isNotBlank(stQuery.getStcd())){
            queryWrapperX.like("stcd",stQuery.getStcd());
        }
        if (StringUtils.isNotBlank(stQuery.getTm())){
            queryWrapperX.eqIfPresent("tm",stQuery.getTm());
        }
        return selectList(queryWrapperX);
    }

    default int deleteMultiple(ArrayList<String> stcdList){
        if (stcdList != null && stcdList.size() >0){
            return deleteBatchIds(stcdList);
        } else {
            return 1;
        }
    }
}
