package com.bixww.forecast.stationstatus.dao;

import com.bixww.forecast.stationstatus.dto.StationDataStatusDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 电站状态查询 DAO（多表关联查询，SQL 维护在对应 XML 中）。
 */
@Mapper
public interface StationStatusDao {

    /**
     * 查询站点窗口内最新状态。
     *
     * @param stcd      站码
     * @param sttpList  测站类型列表
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 站点最新状态列表
     */
    List<StationDataStatusDTO> selectLatestStationStatus(@Param("stcd") String stcd,
                                                         @Param("sttpList") List<String> sttpList,
                                                         @Param("startTime") LocalDateTime startTime,
                                                         @Param("endTime") LocalDateTime endTime);
}
