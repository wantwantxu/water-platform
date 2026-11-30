package com.bixww.ss.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.ss.model.SsHuananConfSyq;
import com.bixww.ss.query.SsHuananConfSyqQuery;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import com.bixww.xcommon.util.StringUtils;
import java.util.List;

public interface SsHuananConfSyqMapper extends BaseMapper<SsHuananConfSyq> {

    default List<SsHuananConfSyq> list(SsHuananConfSyqQuery query){
        String stcd = query.getStcd();
        QueryWrapperX queryWrapperX = new QueryWrapperX<SsHuananConfSyq>();
        if (StringUtils.isNotBlank(stcd)) {
            queryWrapperX.like("STCD", stcd);
        }

        return selectList(queryWrapperX);
    }
}
