package com.bixww.auth.sys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.auth.sys.model.SysRolesBaseLayers;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;

import java.util.List;

public interface SysRolesBaseLayersMapper extends BaseMapper<SysRolesBaseLayers> {

    default List<SysRolesBaseLayers> list(String roleId) {
        return selectList(new QueryWrapperX<SysRolesBaseLayers>().eqIfPresent("role_id", roleId));
    }

    default List<SysRolesBaseLayers> listByBaseLayerId(Long baseLayerId) {
        return selectList(new QueryWrapperX<SysRolesBaseLayers>().eqIfPresent("base_layer_id", baseLayerId));
    }
}
