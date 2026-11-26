package com.bixww.notify.notifyRule.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.notify.notifyRule.model.SsRelPersonnelTag;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;

import java.util.List;

public interface SsRelPersonnelTagMapper extends BaseMapper<SsRelPersonnelTag> {

    default List<SsRelPersonnelTag> list() {
        QueryWrapperX queryWrapperX = new QueryWrapperX<SsRelPersonnelTag>();
        return selectList(queryWrapperX);
    }


    default int deleteByStaffId(Integer staffId) {
        QueryWrapperX queryWrapperX = new QueryWrapperX<SsRelPersonnelTag>();
        queryWrapperX.eq("personnel_id", staffId);
        return delete(queryWrapperX);
    }

}
