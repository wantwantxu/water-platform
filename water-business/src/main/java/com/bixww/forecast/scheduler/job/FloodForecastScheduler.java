package com.bixww.forecast.scheduler.job;

import com.bixww.forecast.objects.config.ForecastModelType;
import com.bixww.forecast.objects.dto.FcstSaveContext;
import com.bixww.forecast.objects.model.SsFcstPlan;
import com.bixww.forecast.objects.model.SsFcstPlanResults;
import com.bixww.forecast.objects.service.*;
import com.bixww.forecast.updown.dto.FcstResultDto;
import com.bixww.forecast.updown.model.SsFcstUpdownRelation;
import com.bixww.forecast.updown.query.FcstResultQuery;
import com.bixww.forecast.updown.service.FcstUpdownCalculatorService;
import com.bixww.forecast.updown.service.SsFcstUpdownRelationService;
import com.bixww.forecast.xaj.hydrologicalModel.RunoffConcentrationResult;
import com.bixww.forecast.xaj.service.XajModelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@ConditionalOnExpression("${platform.jobs.enabled:false} && ${platform.jobs.flood-forecast.enabled:false}")
public class FloodForecastScheduler {
    @Autowired
    private SsFcstObjectsService ssFcstObjectsService;
    @Autowired
    private FcstUpdownCalculatorService fcstUpdownCalculatorService;
    @Autowired
    private SsFcstUpdownRelationService ssFcstUpdownRelationService;
    @Autowired
    private SsFcstPlanResultsService ssFcstPlanResultsService;
    @Autowired
    private XajModelService xajModelService;
    @Autowired
    private SsFcstPlanService fcstPlanService;

    // 每小时运行一次
    @Scheduled(cron = "0 0 * * * ?")
    public void runApiForecastJob() {
        /*LocalDateTime end = LocalDateTime.now();
        LocalDateTime start = end.minusHours(6);

        List<SsFcstObjects> ssFcstObjectsList = ssFcstObjectsService.list();
        for (SsFcstObjects ssFcstObjects : ssFcstObjectsList) {
            String objectsId = ssFcstObjects.getId();
            Double areaKm2 = ssFcstObjects.getArea();

            ForecastResult result = forecastService.forecastFromRealtime(
                    objectsId, 6, 0, start, end, areaKm2
            );

            System.out.println("测站=" + objectsId
                    + " 洪峰流量=" + result.getPeakQ()
                    + " 出现在 " + result.getHydrograph().get(result.getPeakIndex()).getTime());

            List<SsFcstPlanResults> ssFcstPlanResultsList = new ArrayList<>();
            List<TimeSeriesPoint> timeSeriesPointList = result.getHydrograph();
            for (TimeSeriesPoint timeSeriesPoint : timeSeriesPointList) {
                SsFcstPlanResults ssFcstPlanResults = new SsFcstPlanResults();
                ssFcstPlanResults.setModelId(ForecastModelType.API.getId());
                ssFcstPlanResults.setObjectsId(objectsId);
                ssFcstPlanResults.setQ(timeSeriesPoint.getValue());
                ssFcstPlanResults.setTm(Date.from(timeSeriesPoint.getTime().atZone(ZoneId.systemDefault()).toInstant()));
                ssFcstPlanResultsList.add(ssFcstPlanResults);
            }
            ssFcstPlanResultsService.save(ssFcstPlanResultsList);
        }*/
    }

    // 每小时运行一次
    @Scheduled(cron = "0 0 * * * ?")
    public void runXajForecastJob() {
        List<SsFcstPlan> fcstPlanList = fcstPlanService.listByModelId(ForecastModelType.XAJ.getId());
         for (SsFcstPlan ssFcstPlan : fcstPlanList){
            String objectsId = ssFcstPlan.getObjectsId();
            Integer planId = ssFcstPlan.getId();
            RunoffConcentrationResult result = xajModelService.runXajForecast(planId);
            xajModelService.printResultDebug(result, objectsId);

            result = xajModelService.enhanceWithRealisticBaseflow(objectsId, result);
            xajModelService.printResultDebug(result, objectsId);

            FcstSaveContext context = new FcstSaveContext();
            context.setPlanId(planId);
            context.setModelId(ForecastModelType.XAJ.getId());
            context.setObjectsId(ssFcstPlan.getObjectsId());
            context.setResult(result);
            ssFcstPlanResultsService.save(context);
        }
    }

    // 上下游关系法预测
    @Scheduled(cron = "0 0 * * * ?")
    public void runUpdownForecastJob() {
        List<SsFcstPlanResults> ssFcstPlanResultsList = new ArrayList<>();
        List<FcstResultDto> resultList = fcstUpdownCalculatorService.listResult(new FcstResultQuery());
        for (FcstResultDto fcstResultDto : resultList) {
            Integer planId = fcstResultDto.getPlanId();
            Integer modelId = fcstResultDto.getModelId();

            SsFcstPlanResults ssFcstPlanResults = new SsFcstPlanResults();
            ssFcstPlanResults.setPlanId(planId);
            ssFcstPlanResults.setModelId(modelId);
            ssFcstPlanResults.setObjectsId(fcstResultDto.getStcd());
            ssFcstPlanResults.setZ(fcstResultDto.getZ());
            ssFcstPlanResults.setQ(fcstResultDto.getQ());
            ssFcstPlanResults.setTm(fcstResultDto.getTm());
            ssFcstPlanResultsList.add(ssFcstPlanResults);
        }
        ssFcstPlanResultsService.save(ssFcstPlanResultsList);
    }

    // 上下游关系法参数率定
    @Scheduled(cron = "0 0 * * * ?")
    public void runUpdownCalibrationJob() {
        List<SsFcstUpdownRelation> ssFcstUpdownRelationList = ssFcstUpdownRelationService.list(new SsFcstUpdownRelation());
        for (SsFcstUpdownRelation ssFcstUpdownRelation : ssFcstUpdownRelationList) {
            fcstUpdownCalculatorService.updateCalibration(ssFcstUpdownRelation);
        }
    }
}
