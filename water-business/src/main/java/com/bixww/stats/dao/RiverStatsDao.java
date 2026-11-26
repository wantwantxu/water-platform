package com.bixww.stats.dao;

import com.bixww.sl.dto.RiverStationAlertDto;
import com.bixww.sl.query.*;
import com.bixww.secure.abac.annotation.DataScope;

import java.math.BigDecimal;
import java.util.List;

public interface RiverStatsDao {
    // 水文站数量
    @DataScope
    Integer countStations(RiverQueryParam queryParam);
    // 水位超警戒
    @DataScope
    List<RiverStationAlertDto> listExceedWarning(RiverQueryParam queryParam);
    // 水位超保证
    @DataScope
    List<RiverStationAlertDto> listExceedGuarantee(RiverQueryParam queryParam);
    // 最小/最大水位
    @DataScope
    BigDecimal getMinZ(RiverQueryParam queryParam);
    @DataScope
    BigDecimal getMaxZ(RiverQueryParam queryParam);
}
