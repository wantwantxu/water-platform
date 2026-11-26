package com.bixww.forecast.pa.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.bixww.forecast.pa.dto.SsPaValueDTO;
import com.bixww.forecast.pa.model.SsPaValue;
import com.bixww.forecast.pa.query.SsPaValueQuery;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

/**
 * 计算后的前期影响雨量结果;(ss_pa_value)表服务接口
 * @date : 2025-11-5
 */
public interface SsPaValueService extends IService<SsPaValue> {
    /**
     * 查询缺失Pa计算结果的日期
     * @param start
     * @param end
     * @return
     */
    List<LocalDate> getMissingCalcDates(LocalDate start, LocalDate end);

    List<SsPaValueDTO> listByPartitionId(Integer partitionId);
    /**
     * 获取从指定日期开始（含当天）之后的所有 Pa 记录
     * @param planId
     * @param stcd
     * @param startDate
     * @return
     */
    List<SsPaValueDTO> listPaAfter(Integer planId, String stcd, LocalDate startDate);
    /**
     * 获取指定方案和测站的 Pa 值
     *
     * @param planId 方案ID
     * @param stcd 测站编码
     * @param date 指定日期，如果只想按“某一天”获取，传入日期即可
     * @return SsPaValueDTO 或 null
     */
    SsPaValueDTO getPaValue(Integer planId, String stcd, LocalDate date);
    /**
     * 通过ID查询单条数据 
     *
     * @param id 主键
     * @return 实例对象
     */
    SsPaValueDTO getById(Integer id);

    List<SsPaValueDTO> list(SsPaValueQuery query);
    
    /**
     * 分页查询
     *
     * @param ssPaValue 筛选条件
     * @param current 当前页码
     * @param size  每页大小
     * @return
     */
    Page<SsPaValueDTO> listPage(SsPaValueDTO ssPaValue, long current, long size);
    /** 
     * 新增数据
     *
     * @param ssPaValue 实例对象
     * @return 实例对象
     */
    SsPaValueDTO insert(SsPaValueDTO ssPaValue);
    /** 
     * 更新数据
     *
     * @param ssPaValue 实例对象
     * @return 实例对象
     */
    SsPaValueDTO update(SsPaValueDTO ssPaValue);
    /** 
     * 通过主键删除数据
     *
     * @param id 主键
     * @return 是否成功
     */
    Integer deleteById(Integer id);
    /**
     * 通过分区ID删除
     *
     * @param partitionId 分区ID
     * @return 是否成功
     */
    Integer deleteByPartitionId(Integer partitionId);
    /**
     * 通过方案ID删除
     *
     * @param planId  方案ID
     * @return 是否成功
     */
    Integer deleteByPlanId(Integer planId);
}