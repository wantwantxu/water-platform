package com.bixww.ss.service;

import com.bixww.ss.model.SsConfigMapLayer;
import com.bixww.ss.query.SsConfigMapLayerQuery;

import java.math.BigDecimal;
import java.util.List;

public interface SsConfigMapLayerService {

    int save(SsConfigMapLayerQuery query);

    int update(SsConfigMapLayerQuery query);

    int delete(BigDecimal id);

    int deleteMultiple(BigDecimal[] ids);

    List<SsConfigMapLayer> list(SsConfigMapLayerQuery query);
}
