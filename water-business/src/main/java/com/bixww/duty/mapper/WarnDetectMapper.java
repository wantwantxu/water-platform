package com.bixww.duty.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.bixww.duty.model.SsWarnLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 告警检测专用 Mapper，所有 SQL 查询替代原 Spark DataFrame 操作
 * 时间范围由 Java 计算后传入参数，不依赖数据库的 INTERVAL 语法，兼容性更好
 */
@Mapper
public interface WarnDetectMapper {

    // ======================== 缺报检测 ========================

    /**
     * 四段制缺报检测：查找配置的站点中，在指定时间窗口内没有上报数据的
     */
    List<Map<String, Object>> findPeriodicMissingStations(@Param("stcds") List<String> stcds,
                                                          @Param("periodTm") LocalDateTime periodTm,
                                                          @Param("windowStart") LocalDateTime windowStart,
                                                          @Param("windowEnd") LocalDateTime windowEnd);

    /**
     * 连续缺报检测：查找当天存在超过指定分钟间隔的记录
     */
    List<Map<String, Object>> findContinuousMissingStations(@Param("stcds") List<String> stcds,
                                                            @Param("todayStart") LocalDateTime todayStart,
                                                            @Param("now") LocalDateTime now,
                                                            @Param("gapMinutes") int gapMinutes);

    /**
     * 统计近 1 小时内超过间隔的缺报次数（按站）
     */
    List<Map<String, Object>> countHourlyContinuousGaps(@Param("stcds") List<String> stcds,
                                                        @Param("since") LocalDateTime since,
                                                        @Param("now") LocalDateTime now,
                                                        @Param("gapMinutes") int gapMinutes);

    /**
     * 雨量平安报检测：查找配置的站点中，在时间窗口内没有雨量上报的
     */
    List<String> findRainHeartbeatMissingStations(@Param("stcds") List<String> stcds,
                                                  @Param("windowStart") LocalDateTime windowStart,
                                                  @Param("windowEnd") LocalDateTime windowEnd);

    // ======================== 雨量预警 ========================

    /**
     * 计算指定时间窗口内各站点累计降雨量。
     * 仅查询配置站点；优先累加 intv=1，无小时数据的站再累加 intv=0.05，二者不混加。
     */
    List<Map<String, Object>> calcWindowRainfall(@Param("since") LocalDateTime since,
                                                 @Param("stcds") List<String> stcds);

    // ======================== 超阈值预警 ========================

    /**
     * 读取指定时间后各站点最新水位流量
     */
    List<Map<String, Object>> findLatestRiverData(@Param("since") LocalDateTime since);

    // ======================== 四色预警 ========================

    /**
     * 读取指定时间后各站点水位流量数据
     */
    List<Map<String, Object>> findRecentRiverData(@Param("since") LocalDateTime since);

    // ======================== 涨幅预警 ========================

    /**
     * 计算指定时间窗口内各站点水位/流量涨幅
     */
    List<Map<String, Object>> calcRiseValues(@Param("field") String field,
                                             @Param("since") LocalDateTime since);

    // ======================== 流域雨量预警 ========================

    /**
     * 计算指定时间窗口内各站点累计降雨量（流域面雨量）。
     * 仅查询权重站点；优先累加 intv=1，无小时数据的站再累加 intv=0.05，二者不混加。
     */
    List<Map<String, Object>> calcStationRainfallForBasin(@Param("since") LocalDateTime since,
                                                          @Param("stcds") List<String> stcds);

    /**
     * 读取流域雨量站点权重配置
     */
    List<Map<String, Object>> findBasinRainWeights();

    // ======================== 电压预警 ========================

    /**
     * 读取配置站点在指定时间后的最新电池电压（每站一帧）
     */
    List<Map<String, Object>> findRecentVoltageData(@Param("stcds") List<String> stcds,
                                                    @Param("since") LocalDateTime since);

    // ======================== 水电站预警 ========================

    /**
     * 读取水电站指定时间后实时数据（从GP数据源）
     * <p>注意：@DS("gp") 必须标在 Mapper 方法上，不能标在 Service 的 private 方法上——
     * Spring AOP 不拦截 private 方法且不拦截同类自调用，否则数据源切换会失效，查询会落到 master 库。</p>
     */
    @DS("gp")
    List<Map<String, Object>> findPowerStationRecentData(@Param("stationIds") List<String> stationIds,
                                                         @Param("since") LocalDateTime since);

    // ======================== 异常告警 ========================

    /**
     * 读取水电站指定时间后实时数据（用于跳变检测，从GP数据源）
     */
    @DS("gp")
    List<Map<String, Object>> findExceptionStationData(@Param("stationIds") List<String> stationIds,
                                                       @Param("since") LocalDateTime since);
}
