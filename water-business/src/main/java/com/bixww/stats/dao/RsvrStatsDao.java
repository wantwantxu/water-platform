package com.bixww.stats.dao;

import com.bixww.sl.dto.StRsvrRDto;
import com.bixww.sl.query.RsvrQueryParam;
import com.bixww.business.abac.annotation.DataScope;

import java.math.BigDecimal;
import java.util.List;

public interface RsvrStatsDao {
    // 超汛限水位
    @DataScope(tableAlias = "s")
    List<StRsvrRDto> listOutOfFsltdz(RsvrQueryParam param);

    // 超保证水位
    @DataScope(tableAlias = "s")
    List<StRsvrRDto> listOutOfCkflz(RsvrQueryParam param);

    // 超死水位
    @DataScope(tableAlias = "s")
    List<StRsvrRDto> listOutOfDsflz(RsvrQueryParam param);

    // 最新总蓄水量
    @DataScope(tableAlias = "latest")
    Double getSumWOfLatest();

    // 同时超保证或汛限
    @DataScope(tableAlias = "s")
    List<StRsvrRDto> listStationsExceedCkOrFsltdz(RsvrQueryParam param);

    /** 时段内水库最低水位 */
    @DataScope
    BigDecimal getMinRz(RsvrQueryParam param);

    /** 时段内水库最高水位 */
    @DataScope
    BigDecimal getMaxRz(RsvrQueryParam param);
}
