package com.bixww.sl.service;

import com.bixww.sl.dto.*;
import com.bixww.sl.query.StSoilRQuery;

import java.util.List;

/**
 * @description 土壤墒情表Service
 * @author water-platform
 * @date 2021-03-20 10:09:17
 */
public interface StSoilRService {

     List<StSoilRDto> listNew(StSoilRQuery stSoilRQuery);

     /**
      * 条件查询
      */
     List<StSoilRDto> list(StSoilRQuery stSoilRQuery);
}
