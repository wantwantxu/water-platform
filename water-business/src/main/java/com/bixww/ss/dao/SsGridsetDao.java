package com.bixww.ss.dao;


import com.bixww.business.abac.annotation.DataScope;
import com.bixww.ss.model.SsGridset;
import com.bixww.ss.query.SsGridsetQuery;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @description NCDao
 * @author water-platform
 * @date 2021-03-28 19:42:00
 */
public interface SsGridsetDao {

    List<String> listLon(String tm);

    String getNewTm();

    @DataScope
    List<SsGridset> listSum(SsGridsetQuery gridsetQuery);

    void insertAll(@Param("list") List<SsGridset> list);
}
