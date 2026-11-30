package com.bixww.auth.sys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.auth.sys.model.SysRolesLayers;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;

import java.util.List;

public interface SysRolesLayersMapper extends BaseMapper<SysRolesLayers> {

    default List<SysRolesLayers> list(String roleId) {
        return selectList(new QueryWrapperX<SysRolesLayers>().eqIfPresent("role_id", roleId));
    }

    default List<SysRolesLayers> listByLayerId(Long layerId) {
        return selectList(new QueryWrapperX<SysRolesLayers>().eqIfPresent("layer_id", layerId));
    }
}
