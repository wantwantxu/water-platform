package com.bixww.video.ss.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.video.ss.model.SsVideoConfig;
import com.bixww.video.ss.query.SsVideoQuery;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import com.bixww.xcommon.util.StringUtils;

public interface SsVideoConfigMapper extends BaseMapper<SsVideoConfig> {

    default SsVideoConfig list(SsVideoQuery query) {
        String stcd = query.getStcd();
        QueryWrapperX queryWrapperX = new QueryWrapperX<SsVideoConfig>();
        if (StringUtils.isNotBlank(stcd)) {
            queryWrapperX.eqIfPresent("stcd", stcd);
        }
        return selectOne(queryWrapperX);
    }
}
