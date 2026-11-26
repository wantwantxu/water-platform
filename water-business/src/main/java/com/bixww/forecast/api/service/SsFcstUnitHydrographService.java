package com.bixww.forecast.api.service;

import com.bixww.forecast.api.model.SsFcstUnitHydrograph;

import java.util.List;

/**
 * 单位线表;(ss_fcst_unit_hydrograph)表服务接口
 * @date : 2025-9-1
 */
public interface SsFcstUnitHydrographService{
    int saveBatch(String objectsId, List<SsFcstUnitHydrograph> list);

     List<SsFcstUnitHydrograph> list(String objectsId);
    
    /** 
     * 通过ID查询单条数据 
     *
     * @param id 主键
     * @return 实例对象
     */
    SsFcstUnitHydrograph getById(Integer id);

    /** 
     * 新增数据
     *
     * @param ssFcstUnitHydrograph 实例对象
     * @return 实例对象
     */
    SsFcstUnitHydrograph insert(SsFcstUnitHydrograph ssFcstUnitHydrograph);
    /** 
     * 更新数据
     *
     * @param ssFcstUnitHydrograph 实例对象
     * @return 实例对象
     */
    SsFcstUnitHydrograph update(SsFcstUnitHydrograph ssFcstUnitHydrograph);
    /** 
     * 通过主键删除数据
     *
     * @param id 主键
     * @return 是否成功
     */
    boolean deleteById(Integer id);
}