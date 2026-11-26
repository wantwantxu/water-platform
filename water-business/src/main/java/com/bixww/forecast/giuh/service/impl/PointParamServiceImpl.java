package com.bixww.forecast.giuh.service.impl;

import com.bixww.forecast.giuh.model.RiverNet;
import com.bixww.forecast.objects.model.SsFcstObjects;
import com.bixww.forecast.giuh.service.PointParamService;
import com.bixww.forecast.objects.service.SsFcstObjectsService;
import com.bixww.forecast.giuh.service.RiverNetService;
import com.bixww.forecast.giuh.vo.PointParamVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PointParamServiceImpl implements PointParamService {
    @Autowired
    private SsFcstObjectsService riverBasinService;
    @Autowired
    private RiverNetService riverNetService;

    @Override
    public void update(PointParamVo pointParamVo) {
        SsFcstObjects fcstObjects = pointParamVo.getHygro();
        List<RiverNet> riverNetList = pointParamVo.getRiverNetList();

        riverBasinService.saveOrUpdate(fcstObjects);
        riverNetService.saveOrUpdate(fcstObjects.getId(), riverNetList);
    }
}
