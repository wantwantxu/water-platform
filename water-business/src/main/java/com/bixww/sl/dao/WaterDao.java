package com.bixww.sl.dao;

import com.bixww.sl.dto.MixedWaterLevelDto;
import com.bixww.sl.query.WaterQuery;
import com.bixww.business.abac.annotation.DataScope;
import org.apache.ibatis.annotations.Param;

import java.util.List;


/**
 * 功能描述:
 */
public interface WaterDao {

    @DataScope(tableAlias = "s")
    List<MixedWaterLevelDto> listLatest(@Param("query") WaterQuery query);
}
