package com.bixww.auth.sys.service;

import com.bixww.auth.sys.dto.SysRolesClientsDto;
import com.bixww.auth.sys.query.SysRolesClientsQuery;

import java.util.ArrayList;
import java.util.List;

/**
 * @author water-platform
 * @description 角色应用关联Service
 * @date 2020-05-06 11:01:03
 */
public interface SysRolesClientsService {
    /**
     * 获取所有
     */
    List<SysRolesClientsDto> list(SysRolesClientsQuery query);

    /**
     * 创建
     * @param query
     */
    int insert(SysRolesClientsQuery query);

    /**
     * 批量删除
     * @param query
     */
    int delete(SysRolesClientsQuery query);

    int deleteMultiple(ArrayList<SysRolesClientsQuery> list);
}
