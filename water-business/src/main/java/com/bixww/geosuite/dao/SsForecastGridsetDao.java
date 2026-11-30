package com.bixww.geosuite.dao;

import com.bixww.business.abac.annotation.DataScope;
import com.bixww.geosuite.model.SsForecastGridset;
import com.bixww.geosuite.query.SsForecastGridsetQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SsForecastGridsetDao {

    void insertBatch(List<SsForecastGridset> list);
    void deleteByTime(@Param("queryParam") SsForecastGridsetQuery query);
    //时间列表查询
    @DataScope
    List<SsForecastGridset> getListByTimeList(@Param("queryParam") SsForecastGridsetQuery query);

}
