package com.bixww.forecast.pa.service;

import com.bixww.forecast.pa.model.SsPaPlan;
import com.bixww.forecast.pa.query.SsPaPlanQuery;
import com.bixww.xcommon.vo.Page;
import java.util.List;

public interface SsPaPlanService {

    SsPaPlan getEqName(String planName);

    List<SsPaPlan> listByBasinId(String basinId);

    List<SsPaPlan> list(SsPaPlanQuery query);

    Page<SsPaPlan> list(Page<SsPaPlan> page, SsPaPlanQuery query);

    Integer update(SsPaPlan ssPaPlan);

    Integer insert(SsPaPlan ssPaPlan);
    int delete(SsPaPlan ssPaPlan);

    int deleteWithCascade(Integer planId);
}
