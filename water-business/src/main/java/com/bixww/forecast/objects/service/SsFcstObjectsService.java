package com.bixww.forecast.objects.service;

import com.bixww.forecast.objects.model.SsFcstObjects;
import com.bixww.forecast.giuh.vo.FcstObjectsBoundaryVo;
import com.bixww.xcommon.vo.CommonResult;
import org.geotools.api.referencing.FactoryException;

import java.io.IOException;
import java.util.List;


public interface SsFcstObjectsService {
    /**
     * 根据ID获取
     */
    SsFcstObjects get(String id);
    /**
     * 获取所有
     */
    List<SsFcstObjects> list();

    int save(List<FcstObjectsBoundaryVo> fcstObjectsBoundaryVoList) throws FactoryException, IOException;

    int save(SsFcstObjects fcstObjects);

    int saveOrUpdate(SsFcstObjects fcstObjects);

    CommonResult<Object> remove(String id);
}
