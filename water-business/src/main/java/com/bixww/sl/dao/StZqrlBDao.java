package com.bixww.sl.dao;
import com.bixww.business.abac.annotation.DataScope;
import com.bixww.sl.model.StZqrlB;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

public interface StZqrlBDao {

    @DataScope(tableAlias = "a")
    List<StZqrlB> getList(@Param("queryParam") String stcd);

    void saveOrUpdateBatch(@Param("list") List<StZqrlB> list);

    @DataScope
    List<StZqrlB> listPage(@Param("stcd") String stcd, @Param("offset") int offset, @Param("limit") int limit);

    @DataScope
    List<StZqrlB> listPoints(@Param("stcd") String stcd);

    @DataScope(tableAlias = "r")
    List<Map<String, Object>> stationList();
}
