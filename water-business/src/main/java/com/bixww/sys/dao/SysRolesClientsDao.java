package com.bixww.sys.dao;

import com.bixww.sys.dto.SysRolesClientsDto;
import com.bixww.sys.query.SysRolesClientsQuery;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SysRolesClientsDao {

     List<SysRolesClientsDto> list(@Param("queryParam") SysRolesClientsQuery query);
}
