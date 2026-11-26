package com.bixww.stats.service;

import java.util.List;
import java.util.Map;

/**
 * @description 统计各类型测站数量Service
 * @author water-platform
 */
public interface StationCounterService {
     /**
      * 条件查询
      */
     List<Map<String, Object>> list();
}
