package com.bixww.stats.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bixww.stats.model.SsStatsWaterDay;
import com.bixww.stats.vo.DayavRiverVO;
import com.bixww.stats.vo.FlowTableResponseVO;
import com.bixww.stats.vo.WaterLevelTableResponseVO;

import java.util.List;
import java.util.Map;

/**
 * 日统计-河道水情;(ss_dayav_river)表服务接口
 */
public interface SsStatsWaterDayService {
    /**
     * 获取完整水位日表（含每日、月极值、年极值）
     */
    WaterLevelTableResponseVO getFullWaterLevelTable(String stcd, int year);

    /**
     * 获取完整流量日表（含每日、月极值、年极值）
     */
    FlowTableResponseVO getFullFlowTable(String stcd, int year);

    /**
     * 获取指定测站、指定年份的水位日表数据（按月份分组）
     * @param stcd 测站编码，如 "6061LK06"
     * @param year 年份，如 2025
     * @return Map<月份, List<日数据对象>>，便于前端表格渲染
     */
    Map<Integer, List<DayavRiverVO>> getMonthlyWaterLevelTable(String stcd, int year);
    /**
     * 通过ID查询单条数据 
     *
     * @param stcd 主键
     * @return 实例对象
     */
    SsStatsWaterDay getById(String stcd);


    /**
     * 新增数据
     *
     * @param ssStatsWaterDay 实例对象
     * @return 实例对象
     */
    Integer insert(SsStatsWaterDay ssStatsWaterDay);

    /**
     * 更新数据
     *
     * @param ssStatsWaterDay 实例对象
     * @return 实例对象
     */
    Integer update(SsStatsWaterDay ssStatsWaterDay);

    /**
     * 通过主键删除数据
     *
     * @param stcd 主键
     * @return 是否成功
     */
    Integer deleteById(String stcd);
    /**
     * 判断指定测站指定日期的日平均记录是否已存在
     * （调度任务中使用）
     */
    boolean exists(LambdaQueryWrapper<SsStatsWaterDay> wrapper);

    /**
     * 根据条件删除记录（支持复合查询，如 stcd + tm）
     */
    boolean remove(LambdaQueryWrapper<SsStatsWaterDay> wrapper);

    /**
     * 保存或更新（支持根据 wrapper 判断是否存在）
     * 用于补发数据重新计算场景
     */
    boolean saveOrUpdate(SsStatsWaterDay entity, LambdaQueryWrapper<SsStatsWaterDay> updateWrapper);
}