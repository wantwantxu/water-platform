package com.bixww.forecast.api.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.bixww.forecast.api.dao.SsFcstUnitHydrographDao;
import com.bixww.forecast.api.mapper.SsFcstUnitHydrographMapper;
import com.bixww.forecast.api.model.SsFcstUnitHydrograph;
import com.bixww.forecast.api.service.SsFcstUnitHydrographService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 单位线表;(ss_fcst_unit_hydrograph)表服务接口实现类
 * @date : 2025-9-1
 */
@Service
public class SsFcstUnitHydrographServiceImpl implements SsFcstUnitHydrographService {
    @Autowired
    private SsFcstUnitHydrographDao dao;
    @Autowired
    private SsFcstUnitHydrographMapper mapper;

    @Override
    @Transactional
    public int saveBatch(String objectsId, List<SsFcstUnitHydrograph> list) {
        mapper.delete(new QueryWrapper<SsFcstUnitHydrograph>().eq("objects_id", objectsId));
        int result = dao.insertBatch(objectsId, list);
        return result;
    }


    @Override
    public List<SsFcstUnitHydrograph> list(String objectsId) {
        return mapper.selectList(new QueryWrapper<SsFcstUnitHydrograph>().eq("objects_id", objectsId));
    }

    /**
     * 通过ID查询单条数据 
     *
     * @param id 主键
     * @return 实例对象
     */
    public SsFcstUnitHydrograph getById(Integer id){
        return mapper.selectById(id);
    }

    /** 
     * 新增数据
     *
     * @param ssFcstUnitHydrograph 实例对象
     * @return 实例对象
     */
    public SsFcstUnitHydrograph insert(SsFcstUnitHydrograph ssFcstUnitHydrograph){
        mapper.insert(ssFcstUnitHydrograph);
        return ssFcstUnitHydrograph;
    }
    
    /** 
     * 更新数据
     *
     * @param ssFcstUnitHydrograph 实例对象
     * @return 实例对象
     */
    public SsFcstUnitHydrograph update(SsFcstUnitHydrograph ssFcstUnitHydrograph){
        mapper.update(ssFcstUnitHydrograph, new QueryWrapper<>());
        return getById(ssFcstUnitHydrograph.getId());
    }
    
    /** 
     * 通过主键删除数据
     *
     * @param id 主键
     * @return 是否成功
     */
    public boolean deleteById(Integer id) {
        int total = mapper.deleteById(id);
        return total > 0;
    }
}