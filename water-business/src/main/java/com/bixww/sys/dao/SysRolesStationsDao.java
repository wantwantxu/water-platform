package com.bixww.sys.dao;

import com.bixww.sys.dto.SysRolesStationsDto;
import com.bixww.sys.model.SysRolesStations;
import com.bixww.sys.query.SysRolesStationsQuery;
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
