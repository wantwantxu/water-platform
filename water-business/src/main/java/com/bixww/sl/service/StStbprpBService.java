package com.bixww.sl.service;

import com.bixww.sl.model.StStbprpB;
import com.bixww.sl.query.StationQuery;

import java.util.List;

/**
 * @author water-platform
 * @description st_stbprp_bService
 * @date 2021-03-20 09:01:51
 */
public interface StStbprpBService {
    StStbprpB get(String stcd);

    List<StStbprpB> listByKeyword(String keyword);

    int insert(StStbprpB record);

    int insertBatch(List<StStbprpB> list);

    int deleteByStcd(String stcd);

    int update(StStbprpB record);
    /**
     * 根据条件查询测站列表
     * @param query 查询条件对象
     * @return 符合条件的测站列表
     */
    List<StStbprpB> list(StationQuery query);

    List<StStbprpB> listAll();
}
