package com.bixww.forecast.objects.service.impl;

import com.bixww.forecast.objects.dto.FcstSaveContext;
import com.bixww.forecast.objects.mapper.SsFcstPlanResultsMapper;
import com.bixww.forecast.objects.model.SsFcstPlanResults;
import com.bixww.forecast.objects.query.FcstPlanResultsQuery;
import com.bixww.forecast.objects.service.SsFcstPlanResultsService;
import com.bixww.forecast.xaj.hydrologicalModel.RunoffConcentrationResult;
import com.bixww.sl.service.StZqrlBService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;


@Service
public class SsFcstPlanResultsServiceImpl implements SsFcstPlanResultsService {
    private static final Logger log = LoggerFactory.getLogger(SsFcstPlanResultsServiceImpl.class);
    @Autowired
    private SsFcstPlanResultsMapper mapper;
    @Autowired
    private StZqrlBService stZqrlBService;
    @Override
    public List<SsFcstPlanResults> list(String objectsId) {
        return mapper.list(objectsId);
    }

    @Override
    public List<SsFcstPlanResults> list(FcstPlanResultsQuery query) {
        return mapper.list(query);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int save(FcstSaveContext fcstSaveContext) {
        Integer planId = fcstSaveContext.getPlanId();
        Integer modelId = fcstSaveContext.getModelId();
        String objectsId = fcstSaveContext.getObjectsId();
        RunoffConcentrationResult result = fcstSaveContext.getResult();
        List<SsFcstPlanResults> ssFcstPlanResultsList = new ArrayList<>();
        LocalDateTime startTime = LocalDateTime.now()
                .withMinute(0)
                .withSecond(0)
                .withNano(0);
        int dtHours = 1; // 步长 1h（根据模型设置来改）

        mapper.delete(planId, modelId, objectsId, startTime);
        for (int i = 0; i < result.Length; ++i) {
            LocalDateTime forecastTime = startTime.plusHours((long) i * dtHours);
            Double qValue = result.Q[i];
            Double zValue = null;
            if (qValue != null) {
                try {
                    zValue = stZqrlBService.getZByQ(objectsId, qValue);
                } catch (Exception ignore) {
                }
            }
            SsFcstPlanResults ssFcstPlanResults = new SsFcstPlanResults();
            ssFcstPlanResults.setPlanId(planId);
            ssFcstPlanResults.setModelId(modelId);
            ssFcstPlanResults.setObjectsId(objectsId);
            ssFcstPlanResults.setZ(zValue);
            ssFcstPlanResults.setQ(qValue);
            ssFcstPlanResults.setTm(Date.from(forecastTime.atZone(ZoneId.systemDefault()).toInstant()));
            ssFcstPlanResultsList.add(ssFcstPlanResults);
        }
        return this.save(ssFcstPlanResultsList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int save(List<SsFcstPlanResults> list) {
        int result = 0;
        for(SsFcstPlanResults ssFcstPlanResults : list) {
            SsFcstPlanResults exist = mapper.listByObjectsIdAndTm(ssFcstPlanResults.getObjectsId(), ssFcstPlanResults.getTm());
            if(null != exist) {
                exist.setQ(ssFcstPlanResults.getQ());
                result += mapper.updateById(exist);
            }else{
                result += mapper.insert(ssFcstPlanResults);
            }
        }
        return result;
    }




    @Override
    public Long exists(Integer planId, Integer modelId, String objectsId, LocalDateTime tm) {
        return mapper.exists(planId, modelId, objectsId, tm);
    }
}
