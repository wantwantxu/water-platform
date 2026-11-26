package com.bixww.forecast.xaj.service.impl;

import com.bixww.forecast.objects.config.ForecastModelType;
import com.bixww.forecast.objects.dto.ModelInput;
import com.bixww.forecast.objects.dto.XajParamDTO;
import com.bixww.forecast.objects.model.SsFcstPlanParams;
import com.bixww.forecast.objects.query.ArealRainQuery;
import com.bixww.forecast.objects.service.RainService;
import com.bixww.forecast.objects.service.SsFcstPlanParamsService;
import com.bixww.forecast.objects.utils.ArealRainUtil;
import com.bixww.forecast.objects.utils.XajParamConverter;
import com.bixww.forecast.xaj.hydrologicalModel.RunoffConcentrationResult;
import com.bixww.forecast.xaj.hydrologicalModel.XajModel;
import com.bixww.forecast.xaj.service.XajModelService;
import com.bixww.sl.dto.StRsvrRDto;
import com.bixww.sl.query.RsvrQueryParam;
import com.bixww.sl.service.StRsvrRService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.OptionalDouble;

@Slf4j
@Service
public class XajModelServiceImpl implements XajModelService {

    @Autowired
    private SsFcstPlanParamsService fcstPlanParamsService;
    @Autowired
    private RainService rainService;
    @Autowired
    private StRsvrRService stRsvrRService;

    private static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /**
     * 执行新安江模型预报（带基流修正 + 枯水期兜底）
     */
    @Override
    public RunoffConcentrationResult runXajForecast(Integer planId, List<Double> arealRainList) {
        log.info("=== 新安江预报开始 === 方案ID: {}, 面雨量序列长度: {}", planId, arealRainList.size());

        // 1. 数据准备
        ModelInput input = ArealRainUtil.convertToModelInput(arealRainList);
        double[] rainfall = input.getRainfall();

        // 2. 参数加载
        List<SsFcstPlanParams> paramsList = fcstPlanParamsService.list(planId, ForecastModelType.XAJ.getId());
        XajParamDTO params = XajParamConverter.toDto(paramsList);
        log.info("新安江参数: WUM={}, WLM={}, K={}, C={}, B={}, IMP={}, SM={}, EX={}, KSS={}, KKSS={}, KKG={}",
                params.getWUM(), params.getWLM(), params.getK(), params.getC(),
                params.getB(), params.getIMP(), params.getSM(), params.getEX(),
                params.getKSS(), params.getKKSS(), params.getKKG());

        // 3. 运行纯三水源模型（不含基流）
        XajModel model = new XajModel();
        model.SetSoilWaterStorageParam(params.getWUM(), params.getWLM(), 100)
                .SetEvapotranspirationParam(params.getK(), params.getC())
                .SetRunoffGenerationParam(params.getB(), params.getIMP())
                .SetSourcePartitionParam(params.getSM(), params.getEX(), params.getKSS(), 0.05)
                .SetRunoffConcentrationParam(params.getKKSS(), params.getKKG(), 537);

        RunoffConcentrationResult rawResult = model
                .ComputeRunoffGeneration(rainfall, input.getEvaporation(), 0, 0, 0)
                .ComputeSourcePartition(9.86, 2)
                .ComputeRunoffConcentration(44.35, 19.23, 2)
                .GetResult();
        return rawResult;
    }

    @Override
    public RunoffConcentrationResult runXajForecast(Integer planId) {
        ArealRainQuery query = new ArealRainQuery();
        query.setPlanId(planId);
        query.setModelId(ForecastModelType.XAJ.getId());
        query.setStartTime(LocalDateTime.now().minusDays(3));
        query.setEndTime(LocalDateTime.now());
        query.setIntervalType("hour");

        List<Double> arealRain = rainService.getArealRain(query);
        log.info("取到面雨量 {} 条，时间范围 {} ~ {}", arealRain.size(),
                query.getStartTime().format(DTF), query.getEndTime().format(DTF));

        return runXajForecast(planId, arealRain);
    }

    /** 加入真实基流 + 枯水兜底 */
    public RunoffConcentrationResult enhanceWithRealisticBaseflow(String stcd, RunoffConcentrationResult raw) {
        double initialBaseflow = calculateInitialBaseflow(stcd, raw);
        log.info("【基流计算】站码: {}, 初始基流 = {} m³/s", stcd, initialBaseflow);

        if (isNoRunoffPeriod(raw)) {
            log.warn("【枯水期】检测到完全不产流，使用基流平推（全部记入地下径流）");
            return createBaseflowOnlyResult(initialBaseflow, raw.Length);
        }

        double recessionCoeff = 0.98;
        double[] enhancedQRG = new double[raw.Length];
        double[] enhancedQ   = new double[raw.Length];

        double currentBf = initialBaseflow;
        for (int i = 0; i < raw.Length; i++) {
            if (i > 0) currentBf *= recessionCoeff;
            if (currentBf < 0.5) currentBf = 0.5;

            enhancedQRG[i] = raw.QRG[i] + currentBf;
            enhancedQ[i]   = raw.QRS[i] + raw.QRSS[i] + enhancedQRG[i];
        }

        return new RunoffConcentrationResult(
                raw.QRS.clone(),
                raw.QRSS.clone(),
                enhancedQRG,
                enhancedQ
        );
    }

    private boolean isNoRunoffPeriod(RunoffConcentrationResult r) {
        boolean noRunoff = true;
        for (double q : r.Q) {
            if (q > 2.0) {
                noRunoff = false;
                break;
            }
        }
        return noRunoff;
    }

    /** 仅基流预报结果（枯水期专用，三水源结构完整） */
    private RunoffConcentrationResult createBaseflowOnlyResult(double baseflow, int rawLength) {
        // 关键防御：长度最小为预见期（通常168或240小时），绝不能为0！
        int length = rawLength;
        if (length <= 0) {
            log.warn("检测到 rawResult.Length <= 0，使用默认预见期 168 小时作为基流平推长度");
            length = 168; // 7天小时预报，或你们业务配置的预见期
        }

        double[] QRS  = new double[length];
        double[] QRSS = new double[length];
        double[] QRG  = new double[length];
        double[] Q    = new double[length];

        double current = baseflow > 0 ? baseflow : 1.0; // 再加一层保险，防止 baseflow 也算错了

        for (int i = 0; i < length; i++) {
            if (i > 0) {
                current *= 0.98;
            }
            if (current < 0.5) {
                current = 0.5; // 最小基流保障
            }
            QRS[i] = QRSS[i] = 0.0;
            QRG[i] = current;
            Q[i]   = current;
        }

        RunoffConcentrationResult result = new RunoffConcentrationResult(QRS, QRSS, QRG, Q);
        log.info("生成纯基流预报结果，长度: {} 小时，初始基流: {} → 末尾基流: {}",
                length, baseflow, current);
        return result;
    }
    private double calculateInitialBaseflow(String stcd, RunoffConcentrationResult raw) {
        try {
            LocalDateTime end   = LocalDateTime.now().withMinute(0).withSecond(0).withNano(0);
            LocalDateTime start = end.minusDays(7);

            RsvrQueryParam query = new RsvrQueryParam();
            query.setStcdList(Arrays.asList(stcd));
            query.setStartDate(start);
            query.setEndDate(end);

            List<StRsvrRDto> list = stRsvrRService.listHistoricalData(query);
            log.info("查询实测流量成功，站码: {}, 记录数: {}", stcd, list.size());

            if (!list.isEmpty()) {
                OptionalDouble minOpt = list.stream()
                        .map(StRsvrRDto::getOtq)
                        .filter(Objects::nonNull)
                        .filter(bd -> bd.compareTo(BigDecimal.ZERO) > 0)
                        .mapToDouble(BigDecimal::doubleValue)
                        .max();

                if (minOpt.isPresent()) {
                    double min = minOpt.getAsDouble();
                    log.info("实测最小流量 = {} m³/s（取前7天）", min);
                    return min;
                }
            }
        } catch (Exception e) {
            log.warn("查询实测流量失败，站码: {}，异常: {}", stcd, e.toString());
        }

        if (raw.QRG != null && raw.QRG.length > 0 && raw.QRG[0] > 0.01) {
            log.info("使用模型自身地下径流作为初始基流: {} m³/s", raw.QRG[0]);
            return raw.QRG[0];
        }

        log.info("所有策略均失效，使用兜底基流 1.0 m³/s");
        return 1.0;
    }

    /** 打印前20个时段的详细结果（上线后可以关掉或改成debug级别） */
    public void printResultDebug(RunoffConcentrationResult r, String stcd) {
        log.info("【最终预报结果】站码: {}, 预报长度: {} 小时，前20个时段如下：", stcd, r.Length);
        log.info(String.format("%-12s%12s%12s%12s%12s%12s", "时间步", "QRS", "QRSS", "QRG(含基流)", "总Q", "基流部分"));
        int printNum = Math.min(20, r.Length);
        LocalDateTime baseTime = LocalDateTime.now().withMinute(0).withSecond(0).withNano(0);

        for (int i = 0; i < printNum; i++) {
            double baseflow = r.QRG[i] - (i < r.QRG.length ? r.QRG[i] - (r.Q[i] - r.QRS[i] - r.QRSS[i]) : 0);
            // 更简单粗暴的估算基流（因为上面已经把基流加到 QRG 里了）
            baseflow = r.Q[i] - (r.QRS[i] + r.QRSS[i] + (i < r.QRG.length ? r.QRG[i] - baseflow : 0));
            // 正确算法：基流 = 最终 QRG - 原始 QRG（但原始没保留，这里直接用 Q - QRS - QRSS）
            double actualBaseflow = r.Q[i] - r.QRS[i] - r.QRSS[i];

            log.info(String.format("%-12d%12.2f%12.2f%12.2f%12.2f  ←基流≈%.2f",
                    i+1, r.QRS[i], r.QRSS[i], r.QRG[i], r.Q[i], actualBaseflow));
        }
        if (r.Length > 20) log.info("... 后续省略，共 {} 条", r.Length);
    }
}