package com.bixww.forecast.pa.service;

import com.bixww.forecast.pa.model.SsPaPlanParams;
import com.bixww.forecast.pa.query.PaKQuery;
import com.bixww.forecast.pa.query.SsPaPlanParamsQuery;
import com.bixww.xcommon.vo.Page;

import java.math.BigDecimal;
import java.util.List;

public interface SsPaPlanParamsService {

    boolean existByPlanIdAndStcd(Integer planId, String stcd);

    List<SsPaPlanParams> list(Integer planId);

    List<SsPaPlanParams> list(SsPaPlanParamsQuery query);

    Page<SsPaPlanParams> list(Page<SsPaPlanParams> page, SsPaPlanParamsQuery query);

    int update(SsPaPlanParams ssPaPlanParams);

    int insert(SsPaPlanParams ssPaPlanParams);

    int insert(List<SsPaPlanParams> list);

    /**
     * 删除
     * @param ssPaPlanParams
     * @return
     */
    int delete(SsPaPlanParams ssPaPlanParams);

    /**
     * 根据分区ID删除
     * @param partitionId   分区ID
     * @return
     */
    int deleteByPartitionId(Integer partitionId);

    /**
     * 根据方案ID删除
     * @param planId   方案ID
     * @return
     */
    int deleteByPlanId(Integer planId);

    int updateList(List<SsPaPlanParams> lists);

    BigDecimal getKValue(Integer planId, String stcd);

    BigDecimal getKValueForMonth(PaKQuery query);
}
