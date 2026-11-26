package com.bixww.forecast.api.service;

import com.bixww.forecast.api.model.SsFcstPeakLagTime;

import java.util.List;

/**
 * 洪峰滞时表;(ss_fcst_peak_lag_time)表服务接口
 * @date : 2025-9-1
 */
public interface SsFcstPeakLagTimeService{

    int saveBatch(String objectsId, List<SsFcstPeakLagTime> list);

    List<SsFcstPeakLagTime> list();

     List<SsFcstPeakLagTime> list(String objectsId);
    
    /** 
     * 通过ID查询单条数据 
     *
     * @param id 主键
     * @return 实例对象
     */
    SsFcstPeakLagTime getById(Integer id);
    /**
     * 新增数据
     *
     * @param ssFcstPeakLagTime 实例对象
     * @return 实例对象
     */
    SsFcstPeakLagTime insert(SsFcstPeakLagTime ssFcstPeakLagTime);
    /** 
     * 更新数据
     *
     * @param ssFcstPeakLagTime 实例对象
     * @return 实例对象
     */
    SsFcstPeakLagTime update(SsFcstPeakLagTime ssFcstPeakLagTime);
    /** 
     * 通过主键删除数据
     *
     * @param id 主键
     * @return 是否成功
     */
    boolean deleteById(Integer id);
}