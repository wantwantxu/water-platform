package com.bixww.video.ss.dao;

import com.bixww.business.abac.annotation.DataScope;
import com.bixww.video.ss.model.SsVideo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SsVideoStcdDao {
    @DataScope(stationField = "stcd")
    List<SsVideo> listByStcd(@Param("resourceType") String resourceType, @Param("stcd") String stcd);
}
