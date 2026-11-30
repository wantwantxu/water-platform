package com.bixww.ss.dao;
import com.bixww.business.abac.annotation.DataScope;
import com.bixww.ss.model.SsPa;
import com.bixww.ss.query.SsStcdQuery;
import org.apache.ibatis.annotations.Param;
public interface SsPaStcdDao {

    @DataScope(stationField = "stcd")
    SsPa getRain(@Param("query") SsStcdQuery query);
}
