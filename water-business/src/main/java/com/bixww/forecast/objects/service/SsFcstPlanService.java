package com.bixww.forecast.objects.service;

import com.bixww.forecast.objects.dto.FcstPlanRelStationDto;
import com.bixww.forecast.objects.dto.PlanRelModelAndStationRequest;
import com.bixww.forecast.objects.model.SsFcstPlan;
import com.bixww.forecast.objects.vo.AddFcstPlanAndStationVO;

import java.util.List;

public interface SsFcstPlanService {
    List<SsFcstPlan> listByModelId(Integer modelId);
    List<SsFcstPlan> list(String objectsId, Integer modelId);
    /**
     * 获取所有
     */
    List<SsFcstPlan> list(String objectsId);
    int save(FcstPlanRelStationDto fcstPlanRelStationDto);
    int save(SsFcstPlan ssFcstPlan);
    int save(AddFcstPlanAndStationVO addFcstPlanVO);
    int remove(Integer id);

    int updateRelModelAndStation(PlanRelModelAndStationRequest request);
}
