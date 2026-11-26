package com.bixww.sl.service;

import com.bixww.sl.dto.StPstatRDto;
import com.bixww.sl.query.StQuery;

import java.util.List;

/**
 * @description 降水量统计表Service
 * @author water-platform
 * @date 2021-03-20 10:12:18
 */
public interface StPstatRService{
     /**
      * 条件查询
      */
     List<StPstatRDto> list(StQuery stQuery);

     /**
      * 创建
      */
     int insertStPstatR(StPstatRDto stPstatRDto);

     /**
      * 删除关联
      */
     int delete(StQuery stQuery);

     /**
      * 修改
      */
     int update(StPstatRDto stPstatRDto);
}
