package com.bixww.video.ss.dao;

import com.bixww.business.abac.annotation.DataScope;
import com.bixww.video.ss.dto.SsVideoDto;
import com.bixww.video.ss.model.SsVideo;
import com.bixww.video.ss.query.SsVideoQuery;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SsVideoDao {
    int batchInsert(@Param("list") List<SsVideo> list);
    @DataScope(stationField = "stcd")
    List<SsVideoDto> listWithStation(@Param("queryParam") SsVideoQuery ssVideoQuery);

    @DataScope(stationField = "stcd")
    List<String> getUrlByStcd(String stcd);

    int deleteByIndexCode(String indexCode);

    int updateByIndexCode(@Param("queryParam") SsVideoQuery ssVideoQuery,String indexCode);

}
