package com.bixww.forecast.objects.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.bixww.forecast.objects.mapper.SsFcstObjectsBoundaryMapper;
import com.bixww.forecast.objects.mapper.SsFcstObjectsMapper;
import com.bixww.forecast.objects.mapper.SsFcstPlanRelStationMapper;
import com.bixww.forecast.objects.model.SsFcstObjects;
import com.bixww.forecast.objects.model.SsFcstObjectsBoundary;
import com.bixww.forecast.objects.model.SsFcstPlan;
import com.bixww.forecast.objects.model.SsFcstPlanRelStation;
import com.bixww.forecast.objects.service.SsFcstPlanRelStationService;
import com.bixww.forecast.objects.service.SsFcstPlanService;
import com.bixww.forecast.objects.service.SsFcstObjectsService;
import com.bixww.forecast.giuh.vo.FcstObjectsBoundaryVo;
import com.bixww.xcommon.util.CollectionUtils;
import com.bixww.xcommon.util.StringUtils;
import com.bixww.xcommon.vo.CommonResult;
import org.geotools.api.referencing.FactoryException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class SsFcstObjectsServiceImpl implements SsFcstObjectsService {
    private static final Logger LOGGER = LoggerFactory.getLogger(SsFcstObjectsServiceImpl.class);
    @Autowired
    private SsFcstObjectsMapper ssFcstObjectsMapper;

    @Autowired
    private SsFcstObjectsBoundaryMapper ssFcstObjectsBoundaryMapper;

    @Autowired
    private SsFcstPlanRelStationMapper ssFcstPlanRelStationMapper;

    @Autowired
    private SsFcstPlanRelStationService ssFcstPlanRelStationService;

    @Autowired
    private SsFcstPlanService ssFcstPlanService;

    @Override
    public SsFcstObjects get(String id) {
        return ssFcstObjectsMapper.selectById(id);
    }

    @Override
    public List<SsFcstObjects> list() {
        return ssFcstObjectsMapper.list(null);
    }

    @Override
    public int save(List<FcstObjectsBoundaryVo> fcstObjectsBoundaryVoList) throws FactoryException, IOException {
        LOGGER.info("==============开始保存断面geo相关数据===============");
        int success = 0;
        List<SsFcstObjectsBoundary> ssFcstObjectsBoundaryList = new ArrayList<>();
        // 新增或修改断面地理信息
        for (FcstObjectsBoundaryVo fcstObjectsBoundaryVo : fcstObjectsBoundaryVoList) {
            String id = fcstObjectsBoundaryVo.getId();
            String name = fcstObjectsBoundaryVo.getName();
            String type = fcstObjectsBoundaryVo.getType();
            Double area = fcstObjectsBoundaryVo.getArea();
            String coordinates = fcstObjectsBoundaryVo.getCoordinates();

            SsFcstObjects fcstObjects = this.get(id);
            if (null == fcstObjects) {
                fcstObjects = new SsFcstObjects();
                fcstObjects.setId(id);
                fcstObjects.setName(name);
                fcstObjects.setType(type);
                fcstObjects.setArea(area);
                success += this.save(fcstObjects);
            } else {
                fcstObjects.setName(name);
                success += this.saveOrUpdate(fcstObjects);
            }

            // 流域 地理信息
            if(StringUtils.isNotBlank(coordinates)){
                SsFcstObjectsBoundary ssFcstObjectsBoundary = new SsFcstObjectsBoundary();
                ssFcstObjectsBoundary.setObjectsId(id);
                ssFcstObjectsBoundary.setGeom(coordinates);
                List<SsFcstObjectsBoundary> list = ssFcstObjectsBoundaryMapper.list(id);
                if (CollectionUtils.isNotEmpty(list)) {
                    success += ssFcstObjectsBoundaryMapper.updateById(ssFcstObjectsBoundary);
                } else {
                    success += ssFcstObjectsBoundaryMapper.insert(ssFcstObjectsBoundary);
                }
                ssFcstObjectsBoundaryList.add(ssFcstObjectsBoundary);
            }
        }
        return success;
    }

    @Override
    public int save(SsFcstObjects fcstObjects) {
        return ssFcstObjectsMapper.insert(fcstObjects);
    }


    @Override
    public int saveOrUpdate(SsFcstObjects fcstObjects) {
        String id = fcstObjects.getId();
        if (StringUtils.isNotBlank(id)) {
            return ssFcstObjectsMapper.updateById(fcstObjects);
        } else {
            return ssFcstObjectsMapper.insert(fcstObjects);
        }
    }

    @Override
    @Transactional
    public CommonResult<Object> remove(String id) {
        List<SsFcstPlan> list = ssFcstPlanService.list(id);
        if(CollectionUtils.isNotEmpty(list)){
           return CommonResult.failed("该流域在模型参数配置->新安江模型中有关联方案，请先删除方案");
        }

        ssFcstObjectsMapper.deleteById(id);
        ssFcstObjectsBoundaryMapper.delete(new QueryWrapper<SsFcstObjectsBoundary>().eq("objects_id",id));
        ssFcstPlanRelStationMapper.delete(new QueryWrapper<SsFcstPlanRelStation>().eq("objects_id",id));
        return CommonResult.success();
    }
}
