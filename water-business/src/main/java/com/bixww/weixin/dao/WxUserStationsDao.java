package com.bixww.weixin.dao;

import com.bixww.weixin.dto.WxUserStationsDto;
import com.bixww.weixin.query.WxUserStationsQuery;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface WxUserStationsDao {
    List<WxUserStationsDto> listStation(@Param("query") WxUserStationsQuery query);
    List<WxUserStationsDto> listDiffStation(@Param("query") WxUserStationsQuery query);
}
