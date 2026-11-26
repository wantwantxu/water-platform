package com.bixww.forecast.objects.service.impl;

import com.bixww.forecast.objects.dao.SsFcstPlanDao;
import com.bixww.forecast.objects.dto.*;
import com.bixww.forecast.objects.mapper.SsFcstPlanMapper;
import com.bixww.forecast.objects.model.SsFcstPlan;
import com.bixww.forecast.objects.model.SsFcstPlanParams;
import com.bixww.forecast.objects.model.SsFcstPlanRelStation;
import com.bixww.forecast.objects.service.SsFcstPlanParamsService;
import com.bixww.forecast.objects.service.SsFcstPlanRelStationService;
import com.bixww.forecast.objects.service.SsFcstPlanService;
import com.bixww.forecast.objects.vo.AddFcstPlanAndStationVO;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import com.bixww.xcommon.util.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class SsFcstPlanServiceImpl implements SsFcstPlanService {
    private static final Logger log = LoggerFactory.getLogger(SsFcstPlanServiceImpl.class);
    @Autowired
    private SsFcstPlanMapper mapper;
    @Autowired
    private SsFcstPlanDao dao;
    @Autowired
    private SsFcstPlanRelStationService relStationService;
    @Autowired
    private SsFcstPlanParamsService planParamsService;

    @Override
    public List<SsFcstPlan> listByModelId(Integer modelId) {
        return mapper.selectList(new QueryWrapperX<SsFcstPlan>().eq("model_id", modelId));
    }

    @Override
    public List<SsFcstPlan> list(String objectsId, Integer modelId) {
        return mapper.selectList(new QueryWrapperX<SsFcstPlan>().eq("objects_id", objectsId).eq("model_id", modelId));
    }

    @Override
    public List<SsFcstPlan> list(String objectsId) {
        return mapper.list(objectsId);
    }

    @Override
    public int save(FcstPlanRelStationDto fcstPlanRelStationDto) {
        return relStationService.save(fcstPlanRelStationDto);
    }

    @Override
    public int save(SsFcstPlan ssFcstPlan) {
        return mapper.insert(ssFcstPlan);
    }

    @Override
    @Transactional
    public int save(AddFcstPlanAndStationVO addFcstPlanAndStationVO) {
        Integer modelId = addFcstPlanAndStationVO.getModelId();
        String objectsId = addFcstPlanAndStationVO.getObjectsId();
        SsFcstPlan ssFcstPlan = new SsFcstPlan();
        ssFcstPlan.setName(addFcstPlanAndStationVO.getName());
        ssFcstPlan.setObjectsId(objectsId);
        int result = mapper.insert(ssFcstPlan);
        List<FcstPlanRelStationDto> list = addFcstPlanAndStationVO.getRelStationList();

        FcstPlanRelStationUniqueKey fcstPlanRelStationUniqueKey = new FcstPlanRelStationUniqueKey();
        fcstPlanRelStationUniqueKey.setObjectsId(objectsId);
        fcstPlanRelStationUniqueKey.setPlanId(ssFcstPlan.getId());
        fcstPlanRelStationUniqueKey.setModelId(modelId);
        result += relStationService.save(fcstPlanRelStationUniqueKey, list);
        return result;
    }

    @Override
    public int remove(Integer id) {
        return mapper.deleteById(id);
    }

    @Override
    @Transactional
    public int updateRelModelAndStation(PlanRelModelAndStationRequest request) {
        int result = 0;
        List<FcstPlanRelStation> planRelStationList = request.getPlanRelStationList();
        List<FcstPlanParams> planParamsList = request.getPlanParamsList();
        Integer planId = request.getPlanId();
        Integer modelId = request.getModelId();
        String objectsId = request.getObjectsId();

        // 保存关联的测站数据，先删除，再保存。
        List<SsFcstPlanRelStation> fcstPlanRelStationList = new ArrayList<>();
        if (!CollectionUtils.isEmpty(planRelStationList)) { // 避免空指针
            for (FcstPlanRelStation dto : planRelStationList) {
                SsFcstPlanRelStation entity = new SsFcstPlanRelStation();
                entity.setStcd(dto.getStcd());       // 站点编码
                entity.setStnm(dto.getStnm());       // 站点名称
                entity.setWeight(dto.getWeight());   // 权重（Double 类型一致，直接赋值）
                entity.setObjectsId(objectsId);      // 公共参数：objectsId
                entity.setModelId(modelId);          // 公共参数：modelId（类型一致）
                entity.setPlanId(planId);
                entity.setSttp(null); // 或 entity.setSttp("");
                fcstPlanRelStationList.add(entity);
            }
        }
        FcstPlanRelStationUniqueKey fcstPlanRelStationUniqueKey = new FcstPlanRelStationUniqueKey();
        fcstPlanRelStationUniqueKey.setObjectsId(objectsId);
        fcstPlanRelStationUniqueKey.setPlanId(planId);
        fcstPlanRelStationUniqueKey.setModelId(modelId);
        result += relStationService.delete(fcstPlanRelStationUniqueKey);
        result += relStationService.save(fcstPlanRelStationList);
        // 保存关联的参数数据，先删除，再保存。
        List<SsFcstPlanParams> fcstPlanParamsList = new ArrayList<>();
        if (!CollectionUtils.isEmpty(planParamsList)) { // 避免空指针
            for (FcstPlanParams dto : planParamsList) {
                SsFcstPlanParams entity = new SsFcstPlanParams();
                entity.setPlanId(planId);
                entity.setModelId(modelId);
                entity.setParamsName(dto.getParamsName());
                entity.setParamsValue(dto.getParamsValue());
                entity.setComments(dto.getComments());
                fcstPlanParamsList.add(entity);
            }
        }
        result += planParamsService.delete(planId, modelId);
        result += planParamsService.save(fcstPlanParamsList);
        return result;
    }
}
