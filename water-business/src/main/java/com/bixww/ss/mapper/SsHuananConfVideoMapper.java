package com.bixww.ss.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.ss.model.SsHuananConfVideo;
import com.bixww.ss.query.SsHuananConfVideoQuery;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import com.bixww.xcommon.util.StringUtils;
import java.util.List;

public interface SsHuananConfVideoMapper  extends BaseMapper<SsHuananConfVideo> {

    default List<SsHuananConfVideo> list(SsHuananConfVideoQuery query){
        String type= query.getType();
        QueryWrapperX queryWrapperX = new QueryWrapperX<SsHuananConfVideo>();
        if (StringUtils.isNotBlank(type)) {
            queryWrapperX.like("TYPE", type);
        }

        return selectList(queryWrapperX);
    }
}
