package com.bixww.forecast.giuh.service;

import com.bixww.forecast.giuh.model.RiverNet;
import java.util.List;

public interface RiverNetService {
    /**
     * 获取所有
     */
    List<RiverNet> list(String objectsId);

    void saveOrUpdate(String id, List<RiverNet> riverNetList);
}
