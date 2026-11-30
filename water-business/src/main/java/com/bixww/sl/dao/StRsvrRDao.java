package com.bixww.sl.dao;

import com.bixww.sl.dto.LatestRsvrDto;
import com.bixww.sl.dto.StRsvrRDto;
import com.bixww.sl.query.RsvrQueryParam;
import com.bixww.business.abac.annotation.DataScope;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface StRsvrRDao {
    @DataScope
    List<StRsvrRDto> listHistoricalData(RsvrQueryParam param);
    // 批量插入
    void insertBatch(List<StRsvrRDto> list);

    // 批量 upsert（推荐）
    void saveOrUpdateBatch(List<StRsvrRDto> list);

    // 最新水情列表（带站信息 + 特征值）
    @DataScope(tableAlias = "s")
    List<LatestRsvrDto> getLatestByStation(RsvrQueryParam param);

    // 最新总蓄水量
    @DataScope
    Double getSumWOfLatest();

    /**
     * 查询指定日期当天有数据的测站列表
     * @param stm       开始时间
     * @param etm       结束时间
     * @return 测站列表
     */
    @DataScope
    List<String> listStcdByDate(@Param("stm") LocalDateTime stm, @Param("etm") LocalDateTime etm);

}
