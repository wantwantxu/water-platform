package com.bixww.forecast.giuh.service.impl;

import com.bixww.forecast.giuh.dto.*;
import com.bixww.forecast.giuh.query.LandformRunoffQuery;
import com.bixww.forecast.giuh.service.LandformUnitLineService;
import com.bixww.forecast.objects.config.ForecastModelType;
import com.bixww.forecast.objects.dto.FcstObjectsRelStcdMeanDto;
import com.bixww.forecast.objects.mapper.SsFcstPlanParamsMapper;
import com.bixww.forecast.objects.model.SsFcstObjects;
import com.bixww.forecast.objects.model.SsFcstPlanParams;
import com.bixww.forecast.objects.service.SsFcstObjectsService;
import com.bixww.forecast.objects.service.SsFcstPlanParamsService;
import com.bixww.forecast.objects.service.SsFcstPlanRelStationService;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import com.bixww.xcommon.util.DateUtils;
import org.apache.commons.math3.special.Gamma;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class LandformUnitLineServiceImpl implements LandformUnitLineService {

    @Autowired
    private SsFcstObjectsService ssFcstObjectsService;
    @Autowired
    private SsFcstPlanRelStationService relStcdService;
    @Autowired
    private SsFcstPlanParamsService ssFcstPlanParamsService;
    @Autowired
    private SsFcstPlanParamsMapper ssFcstPlanParamsMapper;

    /**
     * 主入口：根据地貌参数计算径流序列
     */
    @Override
    public List<IUHFlowPoint> listRunoff(LandformRunoffQuery param) {
        if (param == null || param.getObjectsId() == null) return new ArrayList<>();

        SsFcstObjects fcstObjects = ssFcstObjectsService.get(param.getObjectsId());
        if (fcstObjects == null) return new ArrayList<>();
        LandformParams landformParams = this.getGiuhParams(null);
        List<FcstObjectsRelStcdMeanDto> relStcdMeanList = relStcdService.listDrp(
                param.getObjectsId(), param.getStm(), param.getEtm()
        );

        // 1. 转换时间步
        List<FcstObjectsRelStcdMeanDto> rainStep = this.convertRainToStep(relStcdMeanList, param.getStepMinutes());

        // 2. 计算净雨
        List<NetRainDto> netRainList = this.listNetRain(rainStep, landformParams);

        // 3. 生成单位线
        float rate = (float) (param.getStepMinutes() / 60.0);
        List<LandformUnitLineDto> iuhList = this.listUnitLine(rate, landformParams);

        // 4. 卷积计算径流
        return this.calcRunoff(netRainList, iuhList, landformParams);
    }

    /** 获取 地貌单位线 参数（从方案参数表中） */
    public LandformParams getGiuhParams(Integer planId) {
        List<SsFcstPlanParams> list = ssFcstPlanParamsMapper.selectList(
                new QueryWrapperX<SsFcstPlanParams>()
                        .eqIfPresent("plan_id", planId)
                        .eq("model_id", ForecastModelType.GIUH.getId())
        );

        LandformParams params = new LandformParams();
        for (SsFcstPlanParams p : list) {
            String name = p.getParamsName().toLowerCase();
            String value = p.getParamsValue();
            if (value == null || value.isEmpty()) continue;
            switch (name) {
                case "rc":
                    params.setRc(Double.parseDouble(value));
                    break;
                case "fc":
                    params.setFc(Double.parseDouble(value));
                    break;
                case "k":
                    params.setK(Double.parseDouble(value));
                    break;
                case "a":
                    params.setA(Double.parseDouble(value));
                    break;
            }
        }
        return params;
    }
    /**
     * 将小时雨量拆分成指定时间步（15/30分钟）
     */
    public List<FcstObjectsRelStcdMeanDto> convertRainToStep(List<FcstObjectsRelStcdMeanDto> rainList, int minutesStep) {
        List<FcstObjectsRelStcdMeanDto> result = new ArrayList<>();
        if (rainList == null || rainList.isEmpty()) return result;

        for (FcstObjectsRelStcdMeanDto item : rainList) {
            Date start = DateUtils.parseDateTime(item.getTm());
            double rainPerHour = item.getAvgData();
            int parts = 60 / minutesStep;
            double perStep = rainPerHour / parts;
            String objectsId = item.getObjectsId();

            for (int i = 0; i < parts; i++) {
                FcstObjectsRelStcdMeanDto sub = new FcstObjectsRelStcdMeanDto();
                Date stepTime = DateUtils.offsetMinute(start, i * minutesStep);
                sub.setTm(DateUtils.format(stepTime, "yyyy-MM-dd HH:mm"));
                sub.setAvgData(perStep);
                sub.setObjectsId(objectsId);
                result.add(sub);
            }
        }
        return result;
    }

    /**
     * 计算净雨（考虑初损）
     */
    public List<NetRainDto> listNetRain(List<FcstObjectsRelStcdMeanDto> relStcdMeanList, LandformParams params) {
        Double rc = params.getRc() != null ? params.getRc() : 0d;
        Double fc = params.getFc() != null ? params.getFc() : 0d;
        Double ig = -rc;
        List<NetRainDto> netRainList = new ArrayList<>();

        for (FcstObjectsRelStcdMeanDto item : relStcdMeanList) {
            Double mean = item.getAvgData() != null ? item.getAvgData() : 0d;
            double netRain;
            if (mean + ig - fc <= 0) {
                netRain = 0d;
                ig = mean + ig - fc;
            } else {
                netRain = mean + ig - fc;
                ig = 0d;
            }
            NetRainDto netRainDto = new NetRainDto();
            netRainDto.setTm(item.getTm());
            netRainDto.setNetrain(Math.round(netRain * 1000.0) / 1000.0);
            netRainList.add(netRainDto);
        }
        return netRainList;
    }

    public List<LandformUnitLineDto> listUnitLine(Float rate, LandformParams params) {
        List<LandformUnitLineDto> unitLineList = new ArrayList<>();
        unitLineList.add(new LandformUnitLineDto(0, 0));

        if (rate == null || rate <= 0 || params.getK() == null || params.getA() == null) return unitLineList;

        for (int i = 1; i <= 180; i++) {
            float t = i * rate;
            double iuh = Math.pow(t / params.getK(), params.getA() - 1) * Math.exp(-t / params.getK())
                    / (params.getK() * Math.exp(Gamma.logGamma(params.getA())));
            iuh = Math.round(iuh * 1000.0) / 1000.0;
            if (t > 1 && iuh <= 0) break;
            unitLineList.add(new LandformUnitLineDto(t, iuh));
        }
        return unitLineList;
    }


    /**
     * 卷积计算径流（净雨 × 单位线 × 面积换算）
     */
    public List<IUHFlowPoint> calcRunoff(List<NetRainDto> netRainList,
                                         List<LandformUnitLineDto> iuhList,
                                         LandformParams landformParams) {

        List<IUHFlowPoint> flowList = new ArrayList<>();
        double area = landformParams.getArea() != null ? landformParams.getArea() : 0;

        if (netRainList == null || iuhList == null || iuhList.isEmpty()) return flowList;

        int rainSize = netRainList.size();
        int unitSize = iuhList.size();

        // 单位换算：mm * km² → m³/s
        double K = 1000.0 / 3600.0;

        for (int t = 0; t < rainSize; t++) {

            IUHFlowPoint point = new IUHFlowPoint();
            point.setTimestamp(netRainList.get(t).getTm());

            List<Double> parts = new ArrayList<>();
            double sumQ = 0; // 累加每行的总流量

            // 分列卷积（逐列展开）
            for (int j = 0; j < unitSize; j++) {

                int rainIndex = t - j;

                double rain = 0;
                if (rainIndex >= 0) {
                    rain = netRainList.get(rainIndex).getNetrain();
                }

                double iuh = iuhList.get(j).getIuh();

                double q = rain * iuh * area * K;

                // 保留 3 位小数
                q = Math.round(q * 1000.0) / 1000.0;

                parts.add(q);
                sumQ += q; // 累加
            }

            // 每行累加值赋给 totalQ
            sumQ = Math.round(sumQ * 1000.0) / 1000.0;
            point.setTotalQ(sumQ);

            point.setParts(parts);
            flowList.add(point);
        }

        return flowList;
    }
}
