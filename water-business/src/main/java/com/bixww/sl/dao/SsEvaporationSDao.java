package com.bixww.sl.dao;

import com.bixww.business.abac.annotation.DataScope;
import com.bixww.sl.dto.SsEvaporationDto;
import com.bixww.sl.query.StationTimeSeriesQuery;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 功能描述: SS_EVAPORATION表
 *
 * @Author: 王辉
 * @Date: 2024-05-29 14:37
 */
public interface SsEvaporationSDao {

    /**
     * 功能描述: 查询测站最近7天的最小蒸发值
     * @Author: 王辉
     * @Date: 2024/5/29 14:48
     **/
    @DataScope
    List<SsEvaporationDto> getSsEvaporationMinValue(@Param("queryParam") StationTimeSeriesQuery query);


    /**
     * 功能描述: 查询测站最近7天的最大蒸发值
     * @Author: 王辉
     * @Date: 2024/5/29 14:48
     **/
    @DataScope
    List<SsEvaporationDto> getSsEvaporationMaxValue(@Param("queryParam") StationTimeSeriesQuery query);
}
