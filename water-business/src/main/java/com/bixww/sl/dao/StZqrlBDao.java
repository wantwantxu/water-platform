package com.bixww.sl.dao;
import com.bixww.secure.abac.annotation.DataScope;
import com.bixww.sl.model.StZqrlB;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

public interface StZqrlBDao {

    @DataScope
    List<StZqrlB> getList(@Param("queryParam") String stcd);

    void saveOrUpdateBatch(@Param("list") List<StZqrlB> list);

    @DataScope
    List<StZqrlB> listPage(@Param("stcd") String stcd, @Param("offset") int offset, @Param("limit") int limit);

    /**
     * 以曲线表为主的站点列表（LEFT JOIN 测站表补名称），含曲线数与点数统计
     */
    List<Map<String, Object>> stationList();
}
