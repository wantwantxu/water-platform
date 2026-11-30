package com.bixww.ss.service;

import com.bixww.ss.model.SsConfigMapBaseLayer;
import com.bixww.ss.query.SsConfigMapBaseLayerQuery;

import java.math.BigDecimal;
import java.util.List;

public interface SsConfigMapBaseLayerService {

    int save(SsConfigMapBaseLayerQuery query);

    int update(SsConfigMapBaseLayerQuery query);

    int delete(BigDecimal id);

    int deleteMultiple(BigDecimal[] ids);

    List<SsConfigMapBaseLayer> list(SsConfigMapBaseLayerQuery query);
}
