package com.bixww.sl.dao;
import com.bixww.business.abac.annotation.DataScope;
import com.bixww.sl.dto.StZvarlBModel;
import com.bixww.sl.model.StZvarlB;
import com.bixww.sl.query.StationQuery;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

public interface StZvarlBDao {
    @DataScope(tableAlias = "a")
    List<StZvarlBModel> getList(@Param("queryParam") StationQuery queryParam);

    @DataScope
    List<StZvarlB> listPoints(@Param("stcd") String stcd);

    /**
     * 以曲线表为主的站点列表（LEFT JOIN 测站表补名称），含曲线数与点数统计
     */
    @DataScope(tableAlias = "r")
    List<Map<String, Object>> stationList();
}
