package com.bixww.video.ys.dao;

import com.bixww.business.abac.annotation.DataScope;
import com.bixww.video.ys.dto.VideoDeviceDto;
import com.bixww.video.ys.model.VideoDevice;
import com.bixww.video.ys.query.VideoQuery;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface VideoDeviceDao {
     @DataScope(stationField = "stcd")
     public List<VideoDeviceDto> listByStcd(String stcd);

     @DataScope(stationField = "stcd")
     List<VideoDevice> list(@Param("queryParam") VideoQuery query);

     String getStcd(int id);

     String listByRvnm(@Param("queryParam") VideoQuery query);
}
