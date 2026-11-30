package com.bixww.auth.sys.dao;

import com.bixww.auth.sys.dto.SysRolesClientsDto;
import com.bixww.auth.sys.query.SysRolesClientsQuery;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SysRolesClientsDao {

     List<SysRolesClientsDto> list(@Param("queryParam") SysRolesClientsQuery query);
}
