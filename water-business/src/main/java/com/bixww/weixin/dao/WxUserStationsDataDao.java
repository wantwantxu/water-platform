package com.bixww.weixin.dao;

import com.bixww.sl.dto.RiverDto;
import com.bixww.weixin.dto.RsvrDto;
import com.bixww.weixin.dto.WxUserWaterQualityDto;
import com.bixww.weixin.query.WxUserStationsQuery;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface WxUserStationsDataDao {
    List<RiverDto> listRiver(@Param("queryParam") WxUserStationsQuery query);
    List<RsvrDto> listRsvr(@Param("queryParam") WxUserStationsQuery query);
    List<WxUserWaterQualityDto> listWaterQuality(@Param("queryParam") WxUserStationsQuery query);
    List<WxUserWaterQualityDto> listNewWaterQuality(@Param("queryParam") WxUserStationsQuery query);
}
