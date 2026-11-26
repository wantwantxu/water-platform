package com.bixww.forecast.objects.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.forecast.objects.model.SsFcstModel;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;

import java.util.List;

public interface SsFcstModelMapper extends BaseMapper<SsFcstModel> {

    default List<SsFcstModel> list() {
        QueryWrapperX<SsFcstModel> queryWrapperX = new QueryWrapperX<SsFcstModel>();
        return selectList(queryWrapperX);
    }
}
