package com.bixww.weixin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.weixin.model.WxUserStations;
import com.bixww.weixin.query.WxUserStationsQuery;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;

import java.util.List;

public interface WxUserStationsMapper extends BaseMapper<WxUserStations> {
    default List<WxUserStations> list(WxUserStationsQuery query) {
        String stcd = query.getStcd();
        String userId = query.getUserId();
        return selectList(new QueryWrapperX<WxUserStations>().eqIfPresent("user_id", userId).eqIfPresent("stcd", stcd));
    }

    default int delete(WxUserStationsQuery query) {
        String userId = query.getUserId();
        String stcd = query.getStcd();
        if (userId == null || userId.trim().isEmpty()) {
            return 0;
        }
        return delete(new QueryWrapperX<WxUserStations>().eq("stcd", stcd).eq("user_id", userId));
    }
}
