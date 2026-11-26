package com.bixww.forecast.pa.service;

import com.bixww.forecast.pa.model.SsPaPartition;

import java.util.List;

public interface SsPaPartitionService {
    List<SsPaPartition> listByPlanId(Integer planId);

    Integer insert(SsPaPartition ssPaPartition);

    int delete(SsPaPartition ssPaPartition);

    int deleteByPlanId(Integer planId);

    Integer update(SsPaPartition ssPaPartition);


}
