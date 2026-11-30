package com.bixww.auth.sys.service;

import com.bixww.auth.sys.dto.SysSystemDto;
import com.bixww.auth.sys.model.SysSystem;
import com.bixww.auth.sys.query.SysSystemQuery;

import java.util.ArrayList;
import java.util.List;

/**
 * 系统管理Service
 */
public interface SysSystemService {

    /**
     * 查询系统列表
     */
    List<SysSystem> list(SysSystemQuery query);

    /**
     * 查询全部启用的系统（供下拉选择使用）
     */
    List<SysSystem> listAll();

    /**
     * 新增系统
     */
    int insert(SysSystemDto sysSystemDto);

    /**
     * 删除系统
     */
    int delete(SysSystemQuery query);

    /**
     * 批量删除系统
     */
    int deleteMultiple(ArrayList<String> systemList);

    /**
     * 修改系统
     */
    int update(SysSystemDto sysSystemDto);
}
