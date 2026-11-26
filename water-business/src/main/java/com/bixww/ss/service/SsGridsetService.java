package com.bixww.ss.service;

import com.bixww.ss.model.SsGridset;
import com.bixww.ss.query.SsGridsetQuery;

import java.util.List;
import java.util.Map;

public interface SsGridsetService {
    /**
     * 获取所有
     */
    boolean read(String url);
    /**
     * 获取所有
     */
    List<SsGridset> list(String riverBasinId, Integer range);
    /**
     * 获取所有
     */
    List<Map<String, String>> list(SsGridsetQuery gridsetQuery);
    /**
     * 获取所有
     */
    List<String> listLon(SsGridsetQuery gridsetQuery);

    String getNewTm();

    List<SsGridset> listSum(SsGridsetQuery gridsetQuery);
}
