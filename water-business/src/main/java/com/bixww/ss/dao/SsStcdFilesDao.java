package com.bixww.ss.dao;

import com.bixww.secure.abac.annotation.DataScope;
import com.bixww.ss.dto.SsStcdFilesDto;
import com.bixww.ss.query.SsStcdFilesQuery;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SsStcdFilesDao {

    @DataScope
    List<SsStcdFilesDto> list(@Param("queryParam") SsStcdFilesQuery query);
}
