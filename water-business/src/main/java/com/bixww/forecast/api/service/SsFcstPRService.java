package com.bixww.forecast.api.service;

import com.bixww.forecast.api.dto.PRMatrixDTO;
import com.bixww.forecast.api.dto.SsFcstPRDTO;
import com.bixww.forecast.api.model.SsFcstPR;

import java.util.List;

/**
 * 降雨径流关系表;(ss_fcst_p_r)表服务接口
 * @date : 2025-9-1
 */
public interface SsFcstPRService{

    int insertBatch(String objectsId, List<SsFcstPR> list);

    List<SsFcstPR> list(String objectsId);
    PRMatrixDTO getMatrix(String objectsId);
    /** 
     * 通过ID查询单条数据 
     *
     * @param id 主键
     * @return 实例对象
     */
    SsFcstPRDTO getById(int id);
    /**
     * 新增数据
     *
     * @param ssFcstPR 实例对象
     * @return 实例对象
     */
    SsFcstPRDTO save(SsFcstPRDTO ssFcstPR);
    /** 
     * 更新数据
     *
     * @param ssFcstPR 实例对象
     * @return 实例对象
     */
    SsFcstPRDTO update(SsFcstPRDTO ssFcstPR);
    /** 
     * 通过主键删除数据
     *
     * @param id 主键
     * @return 是否成功
     */
    Integer deleteById(int id);
}