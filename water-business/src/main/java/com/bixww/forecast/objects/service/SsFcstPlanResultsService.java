package com.bixww.forecast.objects.service;

import com.bixww.forecast.objects.dto.FcstSaveContext;
import com.bixww.forecast.objects.model.SsFcstPlanResults;
import com.bixww.forecast.objects.query.FcstPlanResultsQuery;

import java.time.LocalDateTime;
import java.util.List;

public interface SsFcstPlanResultsService {
    List<SsFcstPlanResults> list(String objectsId);

    /**
     * 获取所有
     */
    List<SsFcstPlanResults> list(FcstPlanResultsQuery query);

    int save(FcstSaveContext fcstSaveContext);

    int save(List<SsFcstPlanResults> list);

    Long exists(Integer planId, Integer modelId, String objectsId, LocalDateTime tm);
}
