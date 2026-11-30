package com.bixww.auth.sys.dao;

import com.bixww.auth.sys.dto.SysRolesStationsDto;
import com.bixww.auth.sys.model.SysRolesStations;
import com.bixww.auth.sys.query.SysRolesStationsQuery;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SysRolesStationsDao {

    /**
     * 展现全部信息
     * @return
     */
    List<SysRolesStationsDto> list(@Param("queryParam")SysRolesStationsQuery query);

    Integer insertAll(@Param("queryParam") List<SysRolesStations> list);
}
