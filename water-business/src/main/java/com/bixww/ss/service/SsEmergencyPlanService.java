package com.bixww.ss.service;
import com.bixww.ss.model.SsEmergencyPlan;
import com.bixww.ss.query.SsEmergencyPlanQuery;
import java.util.List;

public interface SsEmergencyPlanService {

    List<SsEmergencyPlan> list(SsEmergencyPlanQuery query);

    Integer insertEmergencyPlan(SsEmergencyPlan query);

    Integer updateEmergencyPlan(SsEmergencyPlan user);

    Integer deletes(List<Integer> idList);//deleteById

    int deleteById(SsEmergencyPlanQuery query);//deletes
}
