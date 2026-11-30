package com.bixww.ss.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.ss.model.SsStationPushConfig;
import com.bixww.ss.query.SsStationPushConfigQuery;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;

import java.util.List;

public interface SsStationPushConfigMapper extends BaseMapper<SsStationPushConfig> {

    default List<SsStationPushConfig> list(SsStationPushConfigQuery query) {
        String stcd = query.getStcd();
        return selectList(new QueryWrapperX<SsStationPushConfig>().likeIfPresent("stcd", stcd));
    }
}
