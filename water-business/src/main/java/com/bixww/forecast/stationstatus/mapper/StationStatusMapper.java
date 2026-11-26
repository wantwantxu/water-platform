package com.bixww.forecast.stationstatus.mapper;

import com.bixww.forecast.stationstatus.dto.StationDataStatusDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 电站状态查询 Mapper。
 */
@Mapper
public interface StationStatusMapper {
    /**
     * 查询站点窗口内最新状态。
     *
     * @author 徐旺旺
     * @since 2026/4/10 00:00
     * @param stcd 站码
    * @param sttpList 测站类型列表
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return java.util.List
     */
    List<StationDataStatusDTO> selectLatestStationStatus(@Param("stcd") String stcd,
                                              @Param("sttpList") List<String> sttpList,
                                                         @Param("startTime") LocalDateTime startTime,
                                                         @Param("endTime") LocalDateTime endTime);
}