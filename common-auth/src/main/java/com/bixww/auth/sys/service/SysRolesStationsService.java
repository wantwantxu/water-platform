package com.bixww.auth.sys.service;

import com.bixww.auth.sys.dto.SysRolesStationsDto;
import com.bixww.auth.sys.query.SysRolesStationsQuery;

import java.util.ArrayList;
import java.util.List;

/**
 * @author water-platform
 * @description 角色测站关联Service
 * @date 2020-05-06 11:01:03
 */
public interface SysRolesStationsService {
    /**
     * 获取所有
     */
    List<SysRolesStationsDto> list(SysRolesStationsQuery query);

    /**
     * 编辑
     */

    Integer update(SysRolesStationsQuery query);
    /**
     * 创建
     */
    Integer insert(SysRolesStationsQuery query);

    /**
     * 删除
     */
    Integer delete(SysRolesStationsQuery query);

    Integer deleteMultiple(ArrayList<SysRolesStationsQuery> list);
}
