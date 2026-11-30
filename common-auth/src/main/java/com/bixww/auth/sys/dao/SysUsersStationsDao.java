package com.bixww.auth.sys.dao;

import com.bixww.auth.sys.dto.SysUsersStationsDto;
import com.bixww.auth.sys.query.SysUsersStationsQuery;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SysUsersStationsDao {
    /**
     * 查询
     */
    List<SysUsersStationsDto> list(@Param("queryParam") SysUsersStationsQuery queryParam);

    /**
     * 条件查询
     */
    List<SysUsersStationsDto> listSelect(@Param("queryParam") SysUsersStationsQuery queryParam);
}
