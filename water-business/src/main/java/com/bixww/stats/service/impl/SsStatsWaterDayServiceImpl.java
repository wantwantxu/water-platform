package com.bixww.stats.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bixww.stats.dao.SsStatsWaterDayDao;
import com.bixww.stats.mapper.SsStatsWaterDayMapper;
import com.bixww.stats.model.SsStatsWaterDay;
import com.bixww.stats.service.SsStatsWaterDayService;
import com.bixww.stats.vo.DayavFlowVO;
import com.bixww.stats.vo.DayavRiverVO;
import com.bixww.stats.vo.FlowTableResponseVO;
import com.bixww.stats.vo.MonthlyStatsVO;
import com.bixww.stats.vo.WaterLevelTableResponseVO;
import com.bixww.stats.vo.YearlyStatsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 日统计-河道水情;(ss_dayav_river)表服务接口实现类
 */
@Service
public class SsStatsWaterDayServiceImpl extends ServiceImpl<SsStatsWaterDayMapper, SsStatsWaterDay> implements SsStatsWaterDayService {
    @Autowired
    private SsStatsWaterDayMapper mapper;
    @Autowired
    private SsStatsWaterDayDao dao;

    @Override
    public FlowTableResponseVO getFullFlowTable(String stcd, int year) {
        LocalDate startDate = LocalDate.of(year, 1, 1);
        LocalDate endDate = LocalDate.of(year + 1, 1, 1);

        LocalDateTime startTime = startDate.atStartOfDay();
        LocalDateTime endTime = endDate.atStartOfDay();
        List<SsStatsWaterDay> list = dao.listYearlyData(stcd, startTime, endTime);

        FlowTableResponseVO response = new FlowTableResponseVO();

        Map<Integer, List<DayavFlowVO>> monthlyData = new LinkedHashMap<>();
        Map<Integer, List<BigDecimal>> monthlyAvgList = new LinkedHashMap<>();
        for (int month = 1; month <= 12; month++) {
            monthlyData.put(month, new ArrayList<DayavFlowVO>());
            monthlyAvgList.put(month, new ArrayList<BigDecimal>());
        }

        BigDecimal yearSum = BigDecimal.ZERO;
        int yearCount = 0;
        BigDecimal yearMax = null;
        LocalDate yearMaxDate = null;
        BigDecimal yearMin = null;
        LocalDate yearMinDate = null;

        for (SsStatsWaterDay record : list) {
            if (record.getAvgQ() == null) {
                continue;
            }
            LocalDate date = record.getTm();
            int month = date.getMonthValue();
            int day = date.getDayOfMonth();

            DayavFlowVO vo = new DayavFlowVO();
            vo.setDay(day);
            vo.setAvgQ(record.getAvgQ());
            monthlyData.get(month).add(vo);

            monthlyAvgList.get(month).add(record.getAvgQ());
            yearSum = yearSum.add(record.getAvgQ());
            yearCount++;

            if (yearMax == null || record.getAvgQ().compareTo(yearMax) > 0) {
                yearMax = record.getAvgQ();
                yearMaxDate = date;
            }
            if (yearMin == null || record.getAvgQ().compareTo(yearMin) < 0) {
                yearMin = record.getAvgQ();
                yearMinDate = date;
            }
        }
        response.setMonthlyData(monthlyData);

        Map<Integer, MonthlyStatsVO> monthlyStats = new LinkedHashMap<>();
        for (int month = 1; month <= 12; month++) {
            List<BigDecimal> avgs = monthlyAvgList.get(month);
            if (avgs.isEmpty()) {
                monthlyStats.put(month, null);
                continue;
            }

            MonthlyStatsVO stats = new MonthlyStatsVO();
            BigDecimal monthSum = BigDecimal.ZERO;
            BigDecimal monthMax = null;
            BigDecimal monthMin = null;
            LocalDate monthMaxDate = null;
            LocalDate monthMinDate = null;

            for (DayavFlowVO vo : monthlyData.get(month)) {
                BigDecimal value = vo.getAvgQ();
                monthSum = monthSum.add(value);
                LocalDate valueDate = LocalDate.of(year, month, vo.getDay());

                if (monthMax == null || value.compareTo(monthMax) > 0) {
                    monthMax = value;
                    monthMaxDate = valueDate;
                }
                if (monthMin == null || value.compareTo(monthMin) < 0) {
                    monthMin = value;
                    monthMinDate = valueDate;
                }
            }

            stats.setMonthAvg(monthSum.divide(BigDecimal.valueOf(avgs.size()), 3, RoundingMode.HALF_UP));
            stats.setMonthMax(monthMax);
            stats.setMonthMaxDate(monthMaxDate);
            stats.setMonthMin(monthMin);
            stats.setMonthMinDate(monthMinDate);
            monthlyStats.put(month, stats);
        }
        response.setMonthlyStats(monthlyStats);

        YearlyStatsVO yearly = new YearlyStatsVO();
        if (yearCount > 0) {
            yearly.setYearAvg(yearSum.divide(BigDecimal.valueOf(yearCount), 3, RoundingMode.HALF_UP));
        }
        yearly.setYearMax(yearMax);
        yearly.setYearMaxDate(yearMaxDate);
        yearly.setYearMin(yearMin);
        yearly.setYearMinDate(yearMinDate);
        response.setYearlyStats(yearly);

        return response;
    }

    @Override
    public WaterLevelTableResponseVO getFullWaterLevelTable(String stcd, int year) {
        LocalDate startDate = LocalDate.of(year, 1, 1);
        LocalDate endDate   = LocalDate.of(year + 1, 1, 1);

        LocalDateTime startTime = startDate.atStartOfDay();
        LocalDateTime endTime   = endDate.atStartOfDay();
        List<SsStatsWaterDay> list = dao.listYearlyData(stcd, startTime, endTime);

        WaterLevelTableResponseVO response = new WaterLevelTableResponseVO();

        // 1. 按月分组每日数据
        Map<Integer, List<DayavRiverVO>> monthlyData = new LinkedHashMap<>();
        Map<Integer, List<BigDecimal>> monthlyAvgList = new LinkedHashMap<>(); // 用于计算真正月平均
        for (int month = 1; month <= 12; month++) {
            monthlyData.put(month, new ArrayList<DayavRiverVO>());
            monthlyAvgList.put(month, new ArrayList<BigDecimal>());
        }

        // 用于全年极值计算
        BigDecimal yearSum = BigDecimal.ZERO;
        int yearCount = 0;
        BigDecimal yearMax = null;
        LocalDate yearMaxDate = null;
        BigDecimal yearMin = null;
        LocalDate yearMinDate = null;

        for (SsStatsWaterDay record : list) {
            LocalDate date = record.getTm();
            int month = date.getMonthValue();  // JDK8 支持
            int day = date.getDayOfMonth();

            DayavRiverVO vo = new DayavRiverVO();
            vo.setDay(day);
            vo.setAvgZ(record.getAvgZ());
            vo.setMaxZ(record.getMaxZ());
            vo.setMinZ(record.getMinZ());

            monthlyData.get(month).add(vo);

            // 收集日平均用于月平均和年平均计算
            if (record.getAvgZ() != null) {
                monthlyAvgList.get(month).add(record.getAvgZ());

                yearSum = yearSum.add(record.getAvgZ());
                yearCount++;

                // 年极值（使用日平均水位比较）
                if (yearMax == null || record.getAvgZ().compareTo(yearMax) > 0) {
                    yearMax = record.getAvgZ();
                    yearMaxDate = date;
                }
                if (yearMin == null || record.getAvgZ().compareTo(yearMin) < 0) {
                    yearMin = record.getAvgZ();
                    yearMinDate = date;
                }
            }
        }

        response.setMonthlyData(monthlyData);

        // 2. 计算每月极值统计
        Map<Integer, MonthlyStatsVO> monthlyStats = new LinkedHashMap<>();
        for (int month = 1; month <= 12; month++) {
            List<BigDecimal> avgs = monthlyAvgList.get(month);
            List<DayavRiverVO> days = monthlyData.get(month);

            if (avgs.isEmpty()) {
                monthlyStats.put(month, null);
                continue;
            }

            MonthlyStatsVO stats = new MonthlyStatsVO();

            // 月平均 = 所有日平均的平均
            BigDecimal monthSum = BigDecimal.ZERO;
            for (BigDecimal v : avgs) {
                monthSum = monthSum.add(v);
            }
            stats.setMonthAvg(monthSum.divide(BigDecimal.valueOf(avgs.size()), 3, RoundingMode.HALF_UP));

            // 月最高（取所有日最高中的最大值）
            BigDecimal monthMax = null;
            LocalDate monthMaxDate = null;
            for (DayavRiverVO vo : days) {
                if (vo.getMaxZ() != null) {
                    if (monthMax == null || vo.getMaxZ().compareTo(monthMax) > 0) {
                        monthMax = vo.getMaxZ();
                        monthMaxDate = LocalDate.of(year, month, vo.getDay());
                    }
                }
            }
            stats.setMonthMax(monthMax);
            stats.setMonthMaxDate(monthMaxDate);

            // 月最低（取所有日最低中的最小值）
            BigDecimal monthMin = null;
            LocalDate monthMinDate = null;
            for (DayavRiverVO vo : days) {
                if (vo.getMinZ() != null) {
                    if (monthMin == null || vo.getMinZ().compareTo(monthMin) < 0) {
                        monthMin = vo.getMinZ();
                        monthMinDate = LocalDate.of(year, month, vo.getDay());
                    }
                }
            }
            stats.setMonthMin(monthMin);
            stats.setMonthMinDate(monthMinDate);

            monthlyStats.put(month, stats);
        }
        response.setMonthlyStats(monthlyStats);

        // 3. 计算全年极值
        YearlyStatsVO yearly = new YearlyStatsVO();
        if (yearCount > 0) {
            yearly.setYearAvg(yearSum.divide(BigDecimal.valueOf(yearCount), 3, RoundingMode.HALF_UP));
        }
        yearly.setYearMax(yearMax);
        yearly.setYearMaxDate(yearMaxDate);
        yearly.setYearMin(yearMin);
        yearly.setYearMinDate(yearMinDate);
        response.setYearlyStats(yearly);

        return response;
    }

    @Override
    public Map<Integer, List<DayavRiverVO>> getMonthlyWaterLevelTable(String stcd, int year) {
        LocalDate startDate = LocalDate.of(year, 1, 1);
        LocalDate endDate   = LocalDate.of(year + 1, 1, 1);

        LocalDateTime startTime = startDate.atStartOfDay();
        LocalDateTime endTime   = endDate.atStartOfDay();
        List<SsStatsWaterDay> list = dao.listYearlyData(stcd, startTime, endTime);

        // 使用 LinkedHashMap 保证月份顺序 1~12
        Map<Integer, List<DayavRiverVO>> monthlyMap = new LinkedHashMap<>();
        for (int month = 1; month <= 12; month++) {
            monthlyMap.put(month, new ArrayList<>());
        }

        for (SsStatsWaterDay record : list) {
            LocalDate date = record.getTm();
            int month = date.getMonthValue();
            int day = date.getDayOfMonth();

            DayavRiverVO vo = new DayavRiverVO();
            vo.setDay(day);
            vo.setAvgZ(record.getAvgZ());
            vo.setMaxZ(record.getMaxZ());
            vo.setMinZ(record.getMinZ());

            monthlyMap.get(month).add(vo);
        }

        // 补全缺测日（可选：如果想每行31天都补空）
        // 这里不补，前端可自行处理显示为空白

        return monthlyMap;
    }

    /**
     * 通过ID查询单条数据 
     *
     * @param stcd 主键
     * @return 实例对象
     */
    public SsStatsWaterDay getById(String stcd) {
         SsStatsWaterDay poRow = mapper.selectById(stcd);
         return poRow;
     }    

    
    /** 
     * 新增数据
     *
     * @param ssStatsWaterDay 实例对象
     * @return 实例对象
     */
    public Integer insert(SsStatsWaterDay ssStatsWaterDay){
        int result = mapper.insert(ssStatsWaterDay);
        return result;
    }
    
    /** 
     * 更新数据
     *
     * @param ssStatsWaterDay 实例对象
     * @return 实例对象
     */
    public Integer update(SsStatsWaterDay ssStatsWaterDay){
        int result = mapper.updateById(ssStatsWaterDay);
        return result;
    }
    
    /** 
     * 通过主键删除数据
     *
     * @param stcd 主键
     * @return 是否成功
     */
    public Integer deleteById(String stcd){
        int total = mapper.deleteById(stcd);
        return total;
    }

     @Override
     public boolean exists(LambdaQueryWrapper<SsStatsWaterDay> wrapper) {
         return mapper.selectCount(wrapper) > 0;
     }
     /**
      * 根据条件删除（支持 stcd + tm 等复合条件）
      */
     @Override
     public boolean remove(LambdaQueryWrapper<SsStatsWaterDay> wrapper) {
         return super.remove(wrapper);
     }

     /**
      * 保存或更新（根据 updateWrapper 判断是否存在）
      * MyBatis-Plus 原生支持
      */
     @Override
     public boolean saveOrUpdate(SsStatsWaterDay entity, LambdaQueryWrapper<SsStatsWaterDay> updateWrapper) {
         return super.saveOrUpdate(entity, updateWrapper);
     }
 }