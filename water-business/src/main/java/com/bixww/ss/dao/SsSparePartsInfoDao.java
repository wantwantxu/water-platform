package com.bixww.ss.dao;

import com.bixww.ss.query.StQuery;
import com.bixww.ss.dto.SsSparePartsInfoDto;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SsSparePartsInfoDao {

    List<SsSparePartsInfoDto> list(@Param("queryParam") StQuery query);
}
