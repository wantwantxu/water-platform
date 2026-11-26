package com.bixww.ss.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.ss.model.SsRegion;
import com.bixww.ss.query.SsRegionQuery;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import com.bixww.xcommon.util.StringUtils;

import java.util.List;

public interface SsRegionMapper extends BaseMapper<SsRegion> {

    default List<SsRegion> list(SsRegionQuery query){
        String type = query.getType();
        String pAddvcd=query.getPAddvcd();
        QueryWrapperX queryWrapperX = new QueryWrapperX<SsRegion>();
        if (StringUtils.isNotBlank(type)) {
            queryWrapperX.eq("TYPE", type);
        }
        if (StringUtils.isNotBlank(pAddvcd)) {
            queryWrapperX.eq("P_ADDVCD", pAddvcd);
        }

        return selectList(queryWrapperX);
    }
}
