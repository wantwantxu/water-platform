package com.bixww.forecast.giuh.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.forecast.giuh.model.RiverNet;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;

import java.util.List;

public interface RiverNetMapper extends BaseMapper<RiverNet> {

    default List<RiverNet> list(String hygroId, Integer riverNetLevel) {
        QueryWrapperX<RiverNet> queryWrapperX = new QueryWrapperX<RiverNet>().eqIfPresent("hygro_id", hygroId).eqIfPresent("river_net_level", riverNetLevel);
        return selectList(queryWrapperX);
    }
}