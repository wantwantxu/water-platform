package com.bixww.ss.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.business.abac.annotation.DataScope;
import com.bixww.ss.model.SsDataReceptionExp;
import com.bixww.ss.query.SsYbjlQuery;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import com.bixww.xcommon.util.StringUtils;

import java.util.List;


public interface SsDataReceptionExpMapper extends BaseMapper<SsDataReceptionExp> {

    @DataScope
    default List<SsDataReceptionExp> list(SsYbjlQuery queryParam){
        String stnm = queryParam.getStnm();
        QueryWrapperX queryWrapperX = new QueryWrapperX<SsDataReceptionExp>();
        if (StringUtils.isNotBlank(stnm)) {
            queryWrapperX.like("stnm", stnm);
        }
        return selectList(queryWrapperX);
    }
}
