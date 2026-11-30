package com.bixww.auth.sys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.auth.sys.model.SysRolesStations;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import org.apache.poi.ss.formula.functions.T;

import java.util.Collection;
import java.util.List;

public interface SysRolesStationsMapper extends BaseMapper<SysRolesStations> {
    default List<SysRolesStations> list(String roleId) {
        return selectList(new QueryWrapperX<SysRolesStations>().eqIfPresent("role_id",roleId));
    }

    Integer insertBatchSomeColumn(List<SysRolesStations> stcdList);
}
