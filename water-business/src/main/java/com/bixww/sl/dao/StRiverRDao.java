package com.bixww.sl.dao;

import com.bixww.sl.dto.StRiverRDto;
import com.bixww.sl.query.RiverQueryParam;
import com.bixww.business.abac.annotation.DataScope;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface StRiverRDao {
     /**
      * 查询历史水情数据
      */
     @DataScope
     List<StRiverRDto> listHistoricalData(RiverQueryParam param);
     // 多站最新水情
     @DataScope(tableAlias = "s")
     List<StRiverRDto> listLatestWaterByStation(RiverQueryParam queryParam);

     // 批量插入或更新
     int saveOrUpdateBatch(List<StRiverRDto> list);

     /**
      * 查询指定日期当天有数据的测站列表
      * @param stm       开始时间
      * @param etm       结束时间
      * @return 测站列表
      */
     @DataScope
     List<String> listStcdByDate(@Param("stm") LocalDateTime stm, @Param("etm") LocalDateTime etm);

}
