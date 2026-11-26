package com.bixww.forecast.api.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.bixww.forecast.api.dao.SsFcstPeakLagTimeDao;
import com.bixww.forecast.api.mapper.SsFcstPeakLagTimeMapper;
import com.bixww.forecast.api.model.SsFcstPeakLagTime;
import com.bixww.forecast.api.service.SsFcstPeakLagTimeService;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 洪峰滞时表;(ss_fcst_peak_lag_time)表服务接口实现类
 * @date : 2025-9-1
 */
@Service
public class SsFcstPeakLagTimeServiceImpl implements SsFcstPeakLagTimeService {
    @Autowired
    private SsFcstPeakLagTimeMapper mapper;
    @Autowired
    private SsFcstPeakLagTimeDao dao;


    @Override
    public int saveBatch(String objectsId, List<SsFcstPeakLagTime> list) {
        return dao.insertBatch(objectsId, list);
    }

    @Override
    public List<SsFcstPeakLagTime> list() {
        return list(null);
    }

    @Override
    public List<SsFcstPeakLagTime> list(String objectsId) {
        return mapper.selectList(new QueryWrapperX<SsFcstPeakLagTime>().eqIfPresent("objects_id", objectsId));
    }

    /**
     * 通过ID查询单条数据 
     *
     * @param id 主键
     * @return 实例对象
     */
    public SsFcstPeakLagTime getById(Integer id){
        return mapper.selectById(id);
    }

    /** 
     * 新增数据
     *
     * @param ssFcstPeakLagTime 实例对象
     * @return 实例对象
     */
    public SsFcstPeakLagTime insert(SsFcstPeakLagTime ssFcstPeakLagTime){
        mapper.insert(ssFcstPeakLagTime);
        return ssFcstPeakLagTime;
    }
    
    /** 
     * 更新数据
     *
     * @param ssFcstPeakLagTime 实例对象
     * @return 实例对象
     */
    public SsFcstPeakLagTime update(SsFcstPeakLagTime ssFcstPeakLagTime){
        mapper.update(ssFcstPeakLagTime, new QueryWrapper<>());
        return getById(ssFcstPeakLagTime.getId());
    }
    
    /** 
     * 通过主键删除数据
     *
     * @param id 主键
     * @return 是否成功
     */
    public boolean deleteById(Integer id){
        int total = mapper.deleteById(id);
        return total > 0;
    }
}