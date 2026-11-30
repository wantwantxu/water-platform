package com.bixww.auth.sys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.auth.sys.model.SysUsersStations;
import com.bixww.auth.sys.query.SysUsersStationsQuery;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;

import java.util.List;

public interface SysUsersStationsMapper extends BaseMapper<SysUsersStations> {
    default List<SysUsersStations> listSelect(SysUsersStationsQuery query) {
        return selectList(new QueryWrapperX<SysUsersStations>().eqIfPresent("user_id",query.getUserId()).eqIfPresent("status",query.getStatus()));

    }
}
