package com.bixww.ss.dao;

import com.bixww.ss.query.StQuery;
import com.bixww.ss.model.SsDataReceptionExp;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SsDataReceptionExpDao {

    List<SsDataReceptionExp> list(@Param("queryParam") StQuery query);
}
