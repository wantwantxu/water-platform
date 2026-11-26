package com.bixww.notify.notifyRule.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.notify.notifyRule.model.SsTag;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;

import java.util.List;

public interface SsTagMapper extends BaseMapper<SsTag> {

    default List<SsTag> list() {
        QueryWrapperX queryWrapperX = new QueryWrapperX<SsTag>();
        return selectList(queryWrapperX);
    }

}
