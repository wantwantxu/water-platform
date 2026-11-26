package com.bixww.forecast.objects.service;

import com.bixww.forecast.objects.model.SsFcstPlanParams;

import java.util.List;

public interface SsFcstPlanParamsService {
    List<SsFcstPlanParams> list(Integer modelId);

    /**
     * 获取所有
     */
    List<SsFcstPlanParams> list(Integer planId, Integer modelId);

    /**
     * 获取所有
     */
    int delete(Integer planId, Integer modelId);


    int save(SsFcstPlanParams ssFcstPlanParams);

    int save(List<SsFcstPlanParams> list);

    int update(SsFcstPlanParams ssFcstPlanParams);

    int remove(Integer id);
}
