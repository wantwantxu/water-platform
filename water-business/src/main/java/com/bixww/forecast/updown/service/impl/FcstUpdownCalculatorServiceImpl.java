package com.bixww.forecast.updown.service.impl;

import com.bixww.forecast.objects.config.ForecastModelType;
import com.bixww.forecast.updown.dao.SsFcstUpdownRelationDao;
import com.bixww.forecast.updown.dto.FcstResultDto;
import com.bixww.forecast.updown.mapper.SsFcstUpdownRelationMapper;
import com.bixww.forecast.updown.model.SsFcstUpdownRelation;
import com.bixww.forecast.updown.query.FcstResultQuery;
import com.bixww.forecast.updown.service.FcstUpdownCalculatorService;
import com.bixww.forecast.updown.utils.RelationCalibrator;
import com.bixww.sl.mapper.StRiverRMapper;
import com.bixww.sl.model.StRiverR;
import com.bixww.sl.query.StationTimeSeriesQuery;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import com.bixww.xcommon.util.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class FcstUpdownCalculatorServiceImpl implements FcstUpdownCalculatorService {

    private Logger log = LoggerFactory.getLogger(FcstUpdownCalculatorService.class);
    @Autowired
    private StRiverRMapper riverRMapper;
    @Autowired
    private SsFcstUpdownRelationMapper updownRelationMapper;
    @Autowired
    private SsFcstUpdownRelationDao updownRelationDao;
    private static final int STEP_MIN = 5; // 滞时步长

    @Override
    public int saveRelation(SsFcstUpdownRelation ssFcstUpdownRelation) {
        return updownRelationMapper.insert(ssFcstUpdownRelation);
    }

    @Override
    public int updateRelation(SsFcstUpdownRelation ssFcstUpdownRelation) {
        return updownRelationMapper.updateById(ssFcstUpdownRelation);
    }

    @Override
    public int updateCalibration(SsFcstUpdownRelation rel) {
        LocalDateTime start = LocalDateTime.now().minusDays(3);
        LocalDateTime end = LocalDateTime.now();

        // 上下游数据
        String upStcd = rel.getUpStcd();
        String downStcd = rel.getDownStcd();

        StationTimeSeriesQuery upStQuery = new StationTimeSeriesQuery();
        upStQuery.setStcdList(Arrays.asList(upStcd));
        upStQuery.setStartDate(start);
        upStQuery.setEndDate(end);
        StationTimeSeriesQuery downStQuery = new StationTimeSeriesQuery();
        downStQuery.setStcdList(Arrays.asList(downStcd));
        downStQuery.setStartDate(start);
        downStQuery.setEndDate(end);

        List<StRiverR> upList = riverRMapper.list(upStQuery);
        List<StRiverR> downList = riverRMapper.list(downStQuery);
        if (upList.isEmpty() || downList.isEmpty()) throw new IllegalStateException("无数据");

        // 下游数据放入map
        Map<LocalDateTime, Double> downMap = new HashMap<>();
        for (StRiverR r : downList) {
            downMap.put(DateUtils.parseToLocalDateTime(r.getTm()), RelationCalibrator.pickElem(r, rel.getElementType()));
        }

        double bestCorr = -2, bestR2 = -1, bestNse = -999, bestScore = -999;
        int bestLag = rel.getLagMin();
        double[] bestCoef = null;

        for (int lag = rel.getLagMin(); lag <= rel.getLagMax(); lag += 5) {
            List<Double> x = new ArrayList<>(), y = new ArrayList<>();
            for (StRiverR u : upList) {
                LocalDateTime tDown = DateUtils.parseToLocalDateTime(u.getTm()).plusMinutes(lag);
                Double yd = downMap.get(tDown);
                Double xu = RelationCalibrator.pickElem(u, rel.getElementType());
                if (xu != null && yd != null) {
                    x.add(xu);
                    y.add(yd);
                }
            }
            if (x.size() < 20) continue;

            double[] coef;
            List<Double> sim;
            double r2, nse, score;

            if ("QUAD".equalsIgnoreCase(rel.getModelType())) {
                coef = RelationCalibrator.fitQuad(x, y);
                sim = RelationCalibrator.predictQuad(x, coef);
                r2 = RelationCalibrator.rSquared(y, sim);
            } else {
                coef = RelationCalibrator.fitLinear(x, y);
                sim = RelationCalibrator.predictLinear(x, coef);
                r2 = RelationCalibrator.rSquared(y, sim);
            }

            double corr = RelationCalibrator.pearson(x, y);
            nse = RelationCalibrator.nse(y, sim);
            score = RelationCalibrator.score(y, sim);

            log.info("lag={} min, n={}, corr={}, r2={}, nse={}, score={}, coef={}",
                    lag, x.size(), corr, r2, nse, score, Arrays.toString(coef));

            if (corr > bestCorr) {
                bestCorr = corr;
                bestLag = lag;
                bestCoef = coef;
                bestR2 = r2;
                bestNse = nse;
                bestScore = score;
            }
        }

        if (bestCoef == null) throw new IllegalStateException("未找到有效滞时");

        // 更新结果
        rel.setLagMinutes(bestLag);
        rel.setA(bestCoef[0]);
        rel.setB(bestCoef.length > 1 ? bestCoef[1] : 0);
        rel.setC(bestCoef.length > 2 ? bestCoef[2] : 0);
        rel.setR2(bestR2);
        rel.setCorr(bestCorr);
        rel.setNse(bestNse);
        rel.setScore(bestScore);

        log.info("最佳结果: lag={} min, corr={}, r2={}, nse={}, score={}, coef={}",
                bestLag, bestCorr, bestR2, bestNse, bestScore, Arrays.toString(bestCoef));

        return updownRelationMapper.updateById(rel);
    }

    @Override
    public List<FcstResultDto> listResult(FcstResultQuery query) {
        String upstcd = query.getUpstcd();
        String downstcd = query.getDownstcd();

        List<SsFcstUpdownRelation> relationList = updownRelationMapper.selectList(
                new QueryWrapperX<SsFcstUpdownRelation>()
                        .eqIfPresent("up_stcd", upstcd)
                        .eqIfPresent("down_stcd", downstcd)
        );

        List<FcstResultDto> results = new ArrayList<>();
        for (SsFcstUpdownRelation cfg : relationList) {
            String upStcd = cfg.getUpStcd();
            Integer lagMinutes = cfg.getLagMinutes();

            // 查询上游时序数据
            StationTimeSeriesQuery upStQuery = new StationTimeSeriesQuery();
            upStQuery.setStcdList(Arrays.asList(upStcd));
            upStQuery.setStartDate(LocalDateTime.now().minusMinutes(lagMinutes));
            upStQuery.setEndDate(LocalDateTime.now());
            List<StRiverR> upList = riverRMapper.list(upStQuery);

            for (StRiverR data : upList) {
                Date forecastTime = DateUtils.addMinute(DateUtils.parse(data.getTm()), lagMinutes);

                // 1. 根据 element_type 获取上游输入值
                Double inputVal = null;
                if ("Q".equalsIgnoreCase(cfg.getElementType())) {
                    inputVal = data.getQ() != null ? data.getQ().doubleValue() : null;
                } else if ("Z".equalsIgnoreCase(cfg.getElementType())) {
                    inputVal = data.getZ() != null ? data.getZ().doubleValue() : null;
                }

                if (inputVal == null) {
                    continue;
                }
                double a = cfg.getA() != null ? cfg.getA() : 0.0;
                double b = cfg.getB() != null ? cfg.getB().doubleValue() : 0.0;
                double c = cfg.getC() != null ? cfg.getC() : 0.0;
                // 2. 应用关系公式
                double forecastVal;
                if ("QUAD".equalsIgnoreCase(cfg.getModelType())) {
                    // 二次模型
                    forecastVal = a * Math.pow(inputVal, 2) + b * inputVal + c;
                } else {
                    // 线性模型
                    forecastVal = a * inputVal + b;
                }

                // 3. 封装结果
                FcstResultDto fcstResultDto = new FcstResultDto();
                fcstResultDto.setStcd(cfg.getDownStcd());
                fcstResultDto.setModelId(ForecastModelType.UPDOWN.getId());
                fcstResultDto.setTm(forecastTime);

                if ("Q".equalsIgnoreCase(cfg.getElementType())) {
                    fcstResultDto.setQ(forecastVal);
                } else if ("Z".equalsIgnoreCase(cfg.getElementType())) {
                    fcstResultDto.setZ(forecastVal);
                }

                results.add(fcstResultDto);
            }
        }
        return results;
    }

    @Override
    public SsFcstUpdownRelation getByDownStcd(String downStcd) {
        return updownRelationMapper.selectOne(new QueryWrapperX<SsFcstUpdownRelation>().eq("down_stcd", downStcd));
    }
}
