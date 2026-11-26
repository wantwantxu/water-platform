package com.bixww.forecast.pa.dao;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.bixww.forecast.pa.model.SsPaValue;
import com.bixww.xcommon.vo.IPage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

/**
 * 计算后的前期影响雨量结果;(ss_pa_value)表数据库访问层
 * @date : 2025-11-5
 */
@Mapper
public interface SsPaValueDao extends BaseMapper<SsPaValue> {

    List<LocalDate> selectExistCalcDates(@Param("dateList") List<LocalDate> dateList);
    /**
     * 查询缺失Pa计算结果的日期
     * @param start
     * @param end
     * @return
     */
    List<LocalDate> getMissingCalcDates(LocalDate start, LocalDate end);
    /** 
     * 分页查询指定行数据
     *
     * @param page 分页参数
     * @param wrapper 动态查询条件
     * @return 分页对象列表
     */
    IPage<SsPaValue> selectByPage(IPage<SsPaValue> page , @Param(Constants.WRAPPER) Wrapper<SsPaValue> wrapper);
}