package com.bixww.forecast.floodrouting.service.impl;

import com.bixww.forecast.cascade.dto.CascadeResultDTO;
import com.bixww.forecast.cascade.model.SsFcstReachRel;
import com.bixww.forecast.cascade.service.SsFcstReachRelService;
import com.bixww.forecast.floodrouting.query.AdjustParam;
import com.bixww.forecast.floodrouting.query.FloodRoutingQuery;
import com.bixww.forecast.floodrouting.service.FloodRoutingService;
import com.bixww.forecast.objects.config.ForecastModelType;
import com.bixww.forecast.objects.mapper.SsFcstPlanParamsMapper;
import com.bixww.forecast.objects.model.SsFcstPlanParams;
import com.bixww.forecast.xaj.hydrologicalModel.RunoffConcentrationResult;
import com.bixww.forecast.xaj.service.XajModelService;
import com.bixww.sl.dto.LatestRsvrDto;
import com.bixww.sl.model.StZvarlB;
import com.bixww.sl.service.StRsvrRService;
import com.bixww.sl.service.StZqrlBService;
import com.bixww.sl.service.StZvarlBService;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import com.bixww.xcommon.util.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * 多电站河道洪水传播服务实现。
 * <p>
 * 流程：1.取拓扑结构 → 2.判断马斯京根/水量平衡 → 3.逐站计算流量 → 4.ZQ曲线得到水位
 *
 * @author 徐旺旺
 * @since 2026/4/13 10:00
 */
@Service
public class FloodRoutingServiceImpl implements FloodRoutingService {

    /** 闸门流量阈值（m³/s），实测出流小于此值视为闸门关闭 */
    private static final double GATE_FLOW_THRESHOLD = 10D;
    /** 浮点数零值保护 */
    private static final double EPS = 1.0E-6D;
    /** 河道传输衰减率（每步），模拟沿程损失使 adjust 后下游流量逐步递减 */
    // 自定义流量调节时的递减系数（已弃用，流量保持恒定）

    @Autowired
    private SsFcstReachRelService ssFcstReachRelService;
    @Autowired
    private SsFcstPlanParamsMapper ssFcstPlanParamsMapper;
    @Autowired
    private StZqrlBService stZqrlBService;
    @Autowired
    private XajModelService xajModelService;
    @Autowired
    private StRsvrRService stRsvrRService;
    @Autowired
    private StZvarlBService stZvarlBService;

    /**
     * 执行多电站河道洪水传播计算。
     *
     * @author 徐旺旺
     * @since 2026/4/15 10:00
     * @param query 查询参数（站点、总流量、降雨、时长、adjustParams、timeStepMinutes）
     * @return java.util.List<com.bixww.forecast.cascade.dto.CascadeResultDTO>
     */
    @Override
    public List<CascadeResultDTO> route(FloodRoutingQuery query) {
        if (query.getRootObjectsId() == null || query.getRootObjectsId().trim().isEmpty()) {
            throw new IllegalArgumentException("起算站点编码不能为空");
        }

        int durationHours = query.getDurationHours() != null ? query.getDurationHours() : 24;
        int timeStepMinutes = query.getTimeStepMinutes() != null ? query.getTimeStepMinutes() : 60;
        String rootStcd = query.getRootObjectsId();

        // 构建 adjustParam 索引：stcd -> (stepIndex -> flow)
        Map<String, Map<Integer, Double>> adjustMap = buildAdjustMap(query.getAdjustParams());

        // ① 取拓扑结构，得到演算顺序
        List<SsFcstReachRel> relations = ssFcstReachRelService.listDownstreamStcd(rootStcd);
        Map<String, List<String>> graph = buildGraph(relations);
        List<String> sortedStations = topoSort(graph, rootStcd);

        // ② 构建根站入流序列（小时级），再插值到输出步长
        TreeMap<LocalDateTime, Double> rootInflowHourly = buildRootInflowSeries(query, durationHours);
        TreeMap<LocalDateTime, Double> rootInflow = (timeStepMinutes < 60)
                ? interpolateToMinuteStep(rootInflowHourly, timeStepMinutes)
                : rootInflowHourly;

        TreeMap<LocalDateTime, Double> rootOutflow = new TreeMap<>(rootInflow);

        // 对根站出库流量应用 adjustParam
        applyAdjust(rootOutflow, rootStcd, adjustMap);

        // ③ 读取马斯京根参数，K 为级联总传播时间，按河段数分配到每个河段
        double routingDtHours = timeStepMinutes / 60.0;
        int numReaches = Math.max(sortedStations.size() - 1, 1);
        double[] mkCoeff = buildMuskingumCoefficients(query.getPlanId(), routingDtHours, numReaches);

        // ④ 逐站演算（均在输出步长分辨率下进行）
        Map<String, TreeMap<LocalDateTime, Double>> stationInflows = new LinkedHashMap<>();
        Map<String, TreeMap<LocalDateTime, Double>> stationFlows = new LinkedHashMap<>();
        Map<String, String> stationModelTypes = new LinkedHashMap<>();
        
        stationInflows.put(rootStcd, rootInflow);
        stationFlows.put(rootStcd, rootOutflow);
        stationModelTypes.put(rootStcd, "ROOT");

        // 跟踪 adjust 生效步号，逐站传播到下游：下游在该步重置 Muskingum 状态
        Map<String, Integer> adjustEffectiveStep = new HashMap<>();
        TreeMap<Integer, Double> rootAdjust = getStationAdjustMoments(rootStcd, adjustMap);
        if (rootAdjust != null && !rootAdjust.isEmpty()) {
            adjustEffectiveStep.put(rootStcd, rootAdjust.firstKey());
        }

        for (String stcd : sortedStations) {
            if (stcd.equals(rootStcd)) {
                continue;
            }

             TreeMap<LocalDateTime, Double> inflow = mergeUpstreamOutflow(relations, stcd, stationFlows);
            if (inflow == null || inflow.isEmpty()) {
                continue;
            }
            stationInflows.put(stcd, inflow);

            // 从上游继承 adjust 生效步号（取最早的）
            Integer resetStep = null;
            for (SsFcstReachRel rel : relations) {
                if (stcd.equals(rel.getDownstreamStcd())) {
                    Integer upReset = adjustEffectiveStep.get(rel.getUpstreamStcd());
                    if (upReset != null && (resetStep == null || upReset < resetStep)) {
                        resetStep = upReset;
                    }
                }
            }

            // 取实测流量，判断闸门是否开启
            Double observedOutflow = getObservedOutflow(stcd);
            TreeMap<Integer, Double> stationAdjust = getStationAdjustMoments(stcd, adjustMap);

            // 记录本站的 adjust 生效步号（显式或继承）
            if (stationAdjust != null && !stationAdjust.isEmpty()) {
                int minMoment = stationAdjust.firstKey();
                adjustEffectiveStep.put(stcd, resetStep != null ? Math.min(resetStep, minMoment) : minMoment);
            } else if (resetStep != null) {
                adjustEffectiveStep.put(stcd, resetStep);
            }

            // 模拟入流峰值
            double maxSimInflow = inflow.values().stream()
                    .mapToDouble(Double::doubleValue).max().orElse(0);

            TreeMap<LocalDateTime, Double> outflow;
            if (resetStep != null || maxSimInflow > GATE_FLOW_THRESHOLD) {
                // 受 adjust 影响或显著入流 → 强制马斯京根演算
                outflow = routeByMuskingum(mkCoeff, inflow, stationAdjust, resetStep);
                stationModelTypes.put(stcd, (stationAdjust != null && !stationAdjust.isEmpty()) ? "WATER_BALANCE" : "MUSKINGUM");
            } else if (observedOutflow == null || observedOutflow > GATE_FLOW_THRESHOLD) {
                outflow = routeByMuskingum(mkCoeff, inflow, stationAdjust, null);
                stationModelTypes.put(stcd, (stationAdjust != null && !stationAdjust.isEmpty()) ? "WATER_BALANCE" : "MUSKINGUM");
            } else {
                outflow = routeByWaterBalance(inflow, observedOutflow != null ? observedOutflow : 0.0, stationAdjust);
                stationModelTypes.put(stcd, "WATER_BALANCE");
            }

            stationFlows.put(stcd, outflow);
        }

        // ⑤ 组装返回结果（含水位）
        return buildResult(stationInflows, stationFlows, stationModelTypes);
    }

    /* ========================= 入流序列构建 ========================= */

    private TreeMap<LocalDateTime, Double> buildRootInflowSeries(FloodRoutingQuery query, int durationHours) {
        TreeMap<LocalDateTime, Double> inflow = new TreeMap<>();
        LocalDateTime start = LocalDateTime.now().withMinute(0).withSecond(0).withNano(0);

        Double initialFlow = query.getInitialFlow();
        double totalRainfall = query.getTotalRainfall() != null ? query.getTotalRainfall() : 0.0;
        List<Double> rainfallSeries = uniformDistribution(totalRainfall, Math.max(durationHours, 0));

        LatestRsvrDto rsvrDto = stRsvrRService.getLatestByStcd(query.getRootObjectsId());
        double baseflow = rsvrDto != null && rsvrDto.getOtq() != null ? rsvrDto.getOtq().doubleValue() : 0.0;

        RunoffConcentrationResult xajResult = xajModelService.runXajForecast(null, rainfallSeries);
        RunoffConcentrationResult withBaseflow = xajResult != null ? xajResult.addBaseflow(baseflow, 0.98) : null;

        for (int i = 0; i <= durationHours; i++) {
            LocalDateTime t = start.plusHours(i);
            double q;
            if (i == 0 && initialFlow != null) {
                q = initialFlow;
            } else {
                double prev = inflow.getOrDefault(start.plusHours(i - 1), 0.0);
                double increment = (withBaseflow != null && withBaseflow.Q != null && i - 1 < withBaseflow.Q.length)
                        ? withBaseflow.Q[i - 1] : 0.0;
                q = prev * 0.9 + increment * 0.1;
            }
            inflow.put(t, q);
        }
        return inflow;
    }

    private static List<Double> uniformDistribution(double total, int hours) {
        if (hours <= 0) {
            return Collections.emptyList();
        }
        double perHour = total / hours;
        List<Double> list = new ArrayList<>(hours);
        for (int i = 0; i < hours; i++) {
            list.add(perHour);
        }
        return list;
    }

    /* ========================= 拓扑 ========================= */

    private Map<String, List<String>> buildGraph(List<SsFcstReachRel> relations) {
        Map<String, List<String>> graph = new HashMap<>();
        for (SsFcstReachRel rel : relations) {
            if (rel.getUpstreamStcd() == null || rel.getDownstreamStcd() == null) {
                continue;
            }
            graph.computeIfAbsent(rel.getUpstreamStcd(), k -> new ArrayList<>()).add(rel.getDownstreamStcd());
        }
        return graph;
    }

    private List<String> topoSort(Map<String, List<String>> graph, String root) {
        List<String> result = new ArrayList<>();
        Queue<String> queue = new LinkedList<>();
        queue.add(root);
        while (!queue.isEmpty()) {
            String current = queue.poll();
            if (result.contains(current)) {
                continue;
            }
            result.add(current);
            List<String> downs = graph.get(current);
            if (downs != null) {
                for (String d : downs) {
                    if (!result.contains(d)) {
                        queue.add(d);
                    }
                }
            }
        }
        return result;
    }

    /** 汇合指向当前站点的所有上游出流（乘以衰减系数） */
    private TreeMap<LocalDateTime, Double> mergeUpstreamOutflow(List<SsFcstReachRel> relations,
                                                                String stcd,
                                                                Map<String, TreeMap<LocalDateTime, Double>> stationFlows) {
        TreeMap<LocalDateTime, Double> merged = new TreeMap<>();
        for (SsFcstReachRel rel : relations) {
            if (!stcd.equals(rel.getDownstreamStcd())) {
                continue;
            }
            TreeMap<LocalDateTime, Double> upFlow = stationFlows.get(rel.getUpstreamStcd());
            if (upFlow == null) {
                continue;
            }
            double coeff = rel.getAttenuationCoeff() != null ? rel.getAttenuationCoeff() : 1.0;
            for (Map.Entry<LocalDateTime, Double> e : upFlow.entrySet()) {
                merged.merge(e.getKey(), e.getValue() * coeff, Double::sum);
            }
        }
        return merged;
    }

    /* ========================= 实测流量 ========================= */

    /**
     * 获取站点实测出流。
     *
     * @return 实测出流值；无数据时返回 null 以区分"无监测数据"和"出流为0"
     */
    private Double getObservedOutflow(String stcd) {
        try {
            LatestRsvrDto latest = stRsvrRService.getLatestByStcd(stcd);
            return (latest != null && latest.getOtq() != null) ? latest.getOtq().doubleValue() : null;
        } catch (Exception e) {
            return null;
        }
    }

    /* ========================= 演算模型 ========================= */

    /**
     * 从方案参数表读取 K、X，并预计算 C0/C1/C2 系数。
     * <p>
     * K 为整个级联的总传播时间（小时），按河段数等分到每个河段。
     * 这样每个河段的 Muskingum 取合理的传播时间，避免 K_total >> dt 导致响应过慢。
     *
     * @author 徐旺旺
     * @since 2026/4/20 19:00
     * @param planId 方案ID
     * @param routingDtHours 演算步长（小时）
     * @param numReaches 河段数（站点数 - 1）
     * @return double[]
     */
    private double[] buildMuskingumCoefficients(Integer planId, double routingDtHours, int numReaches) {
        double kTotal = 2.0, x = 0.25;

        if (planId != null) {
            List<SsFcstPlanParams> list = ssFcstPlanParamsMapper.selectList(
                    new QueryWrapperX<SsFcstPlanParams>()
                            .eqIfPresent("plan_id", planId)
                            .eq("model_id", ForecastModelType.MUSKINGUM.getId()));
            for (SsFcstPlanParams p : list) {
                if (p.getParamsName() == null || p.getParamsValue() == null) {
                    continue;
                }
                String val = p.getParamsValue().trim();
                if (val.isEmpty()) {
                    continue;
                }
                switch (p.getParamsName().toLowerCase(Locale.ROOT)) {
                    case "k":
                        kTotal = Double.parseDouble(val);
                        break;
                    case "x":
                        x = Double.parseDouble(val);
                        break;
                    default:
                        break;
                }
            }
        }

        // K 总传播时间按河段数等分，并限制不超过步长以保证快速响应
        double dt = routingDtHours;
        double k = Math.min(kTotal / numReaches, dt);

        double denom = k - k * x + 0.5 * dt;
        if (Math.abs(denom) < EPS) {
            return null;
        }
        double c0 = (-k * x + 0.5 * dt) / denom;
        double c1 = (k * x + 0.5 * dt) / denom;
        double c2 = (k - k * x - 0.5 * dt) / denom;
        // 当 dt > 2KX 时 C0 可能为负，将负 C0 合并到 C1，维持质量守恒
        if (c0 < 0) {
            c1 += c0;
            c0 = 0.0;
        }
        // 当 K(1-X) < 0.5dt 时 C2 可能为负，合并到 C1
        if (c2 < 0) {
            c1 += c2;
            c2 = 0.0;
        }
        return new double[]{c0, c1, c2};
    }

    /**
     * 马斯京根法演进。
     * <p>
     * adjustMoments: 本站显式调整（从 moment 起强制设置出库流量，持续到结束）。
    * resetStep: 上游存在 adjust 时传播给下游的生效步号。
    * 当前实现不再在该步将状态硬重置为当前入流，避免下游出库瞬时退化为与入库完全相等。
     *
     * @author 徐旺旺
     * @since 2026/4/20 19:30
     * @param coeff Muskingum 系数 [C0, C1, C2]
     * @param inflowSeries 入流时间序列
     * @param adjustMoments 本站显式调整参数（stepIndex → flow），可为 null
     * @param resetStep 上游 adjust 传播的重置步号，可为 null
     * @return java.util.TreeMap<java.time.LocalDateTime, java.lang.Double>
     */
    private TreeMap<LocalDateTime, Double> routeByMuskingum(double[] coeff,
                                                            TreeMap<LocalDateTime, Double> inflowSeries,
                                                            TreeMap<Integer, Double> adjustMoments,
                                                            Integer resetStep) {
        TreeMap<LocalDateTime, Double> result = new TreeMap<>();
        if (coeff == null || inflowSeries.isEmpty()) {
            result.putAll(inflowSeries);
            return result;
        }

        double c0 = coeff[0], c1 = coeff[1], c2 = coeff[2];
        LocalDateTime[] times = inflowSeries.keySet().toArray(new LocalDateTime[0]);
        double prevI = inflowSeries.get(times[0]);
        double prevO;

        // step 0：初始化
        Double adj0 = getEffectiveAdjust(adjustMoments, 0);
        if (adj0 != null) {
            prevO = adj0;
        } else {
            prevO = prevI;
        }
        result.put(times[0], prevO);

        for (int i = 1; i < times.length; i++) {
            double qin = inflowSeries.get(times[i]);
            Double adj = getEffectiveAdjust(adjustMoments, i);
            double qout;

            if (adj != null) {
                // ① 本站显式调整：从 adjust 生效时刻起设置为恒定流量
                qout = adj;
            } else {
                // ② 继续按 Muskingum 状态方程演算，避免在 resetStep 将出库硬置为当前入流
                qout = c0 * qin + c1 * prevI + c2 * prevO;
                if (qout < 0) {
                    qout = 0;
                }
            }

            result.put(times[i], qout);
            prevI = qin;
            prevO = qout;
        }
        return result;
    }

    /**
     * 取当前步号生效的调整值（从 moment 起持续生效到结束）。
     *
     * @author 徐旺旺
     * @since 2026/4/20 16:00
     * @param adjustMoments 调整参数
     * @param stepIndex 当前步号
     * @return java.lang.Double
     */
    private Double getEffectiveAdjust(TreeMap<Integer, Double> adjustMoments, int stepIndex) {
        if (adjustMoments == null || adjustMoments.isEmpty()) {
            return null;
        }
        Map.Entry<Integer, Double> effective = adjustMoments.floorEntry(stepIndex);
        return effective != null ? effective.getValue() : null;
    }

    /**
     * 水量平衡法（闸门关闭时：当前节点与上游形成水库）。
     * <p>
     * W(t) = W(t-1) + (Qin - Qout) * dt。
     * 支持在指定时间步强制设置出库流量。
     *
     * @author 徐旺旺
     * @since 2026/4/20 14:00
     */
    private TreeMap<LocalDateTime, Double> routeByWaterBalance(TreeMap<LocalDateTime, Double> inflowSeries,
                                                               double observedOutflow,
                                                               TreeMap<Integer, Double> adjustMoments) {
        TreeMap<LocalDateTime, Double> result = new TreeMap<>();
        int stepIndex = 0;
        for (Map.Entry<LocalDateTime, Double> e : inflowSeries.entrySet()) {
            Double adj = getEffectiveAdjust(adjustMoments, stepIndex);
            double qout;
            if (adj != null) {
                // 取生效时刻的步号，设置为恒定流量
                qout = adj;
            } else {
                double qin = e.getValue();
                qout = Math.max(Math.min(qin, observedOutflow), 0);
            }
            result.put(e.getKey(), qout);
            stepIndex++;
        }
        return result;
    }

    /* ========================= adjustParam 工具 ========================= */

    /**
     * 将 adjustParams 列表转为 stcd -> (stepIndex -> flow) 索引。
     *
     * @author 徐旺旺
     * @since 2026/4/15 10:00
     */
    private Map<String, Map<Integer, Double>> buildAdjustMap(List<AdjustParam> adjustParams) {
        Map<String, Map<Integer, Double>> map = new HashMap<>();
        if (adjustParams == null || adjustParams.isEmpty()) {
            return map;
        }
        for (AdjustParam ap : adjustParams) {
            if (ap.getObjectsId() == null || ap.getFlow() == null) {
                continue;
            }
            Integer moment = ap.getMoment();
            map.computeIfAbsent(ap.getObjectsId(), k -> new HashMap<>())
                    .put(moment != null ? moment - 1 : null, ap.getFlow());
        }
        return map;
    }

    /**
     * 对根站出库流量序列应用 adjustParam 覆盖。
     * <p>
     * moment 为 null 的条目作为初始覆盖；非 null 的条目自指定时刻起持续生效覆盖。
     *
     * @author 徐旺旺
     * @since 2026/4/20 14:00
     */
    private void applyAdjust(TreeMap<LocalDateTime, Double> series, String stcd,
                             Map<String, Map<Integer, Double>> adjustMap) {
        if (adjustMap.isEmpty() || !adjustMap.containsKey(stcd)) {
            return;
        }
        Map<Integer, Double> stepFlowMap = adjustMap.get(stcd);
        Double currentAdjust = stepFlowMap.get(null);

        int stepIndex = 0;
        for (Map.Entry<LocalDateTime, Double> entry : series.entrySet()) {
            if (stepFlowMap.containsKey(stepIndex)) {
                currentAdjust = stepFlowMap.get(stepIndex);
            }
            if (currentAdjust != null) {
                entry.setValue(currentAdjust);
            }
            stepIndex++;
        }
    }

    /**
     * 提取站点的非 null moment 调整参数（排序），用于嵌入路由计算。
     *
     * @author 徐旺旺
     * @since 2026/4/20 14:00
     * @param stcd 站点编码
     * @param adjustMap adjustParam 索引
     * @return java.util.TreeMap<java.lang.Integer, java.lang.Double>
     */
    private TreeMap<Integer, Double> getStationAdjustMoments(String stcd,
                                                             Map<String, Map<Integer, Double>> adjustMap) {
        if (adjustMap.isEmpty() || !adjustMap.containsKey(stcd)) {
            return null;
        }
        Map<Integer, Double> stepFlowMap = adjustMap.get(stcd);
        TreeMap<Integer, Double> moments = new TreeMap<>();
        for (Map.Entry<Integer, Double> e : stepFlowMap.entrySet()) {
            if (e.getKey() != null) {
                moments.put(e.getKey(), e.getValue());
            }
        }
        return moments.isEmpty() ? null : moments;
    }

    /* ========================= 水位库容曲线插值 ========================= */

    /**
     * 根据水位库容曲线（ZW），由蓄水量 W 插值计算水位 Z。
     *
     * @author 徐旺旺
     * @since 2026/4/15 10:00
     * @param stcd 站点编码
     * @param storageW 蓄水量（万m³）
     * @return java.lang.Double
     */
    private Double getWaterLevelByStorage(String stcd, double storageW) {
        List<StZvarlB> curve = stZvarlBService.list(stcd);
        if (curve == null || curve.isEmpty()) {
            return null;
        }

        // 曲线已按 rz 升序排列
        double firstW = curve.get(0).getW().doubleValue();
        double lastW = curve.get(curve.size() - 1).getW().doubleValue();

        if (storageW <= firstW) {
            return curve.get(0).getRz().doubleValue();
        }
        if (storageW >= lastW) {
            return curve.get(curve.size() - 1).getRz().doubleValue();
        }

        for (int i = 0; i < curve.size() - 1; i++) {
            double w1 = curve.get(i).getW().doubleValue();
            double w2 = curve.get(i + 1).getW().doubleValue();
            if (storageW >= w1 && storageW <= w2) {
                double z1 = curve.get(i).getRz().doubleValue();
                double z2 = curve.get(i + 1).getRz().doubleValue();
                double ratio = (Math.abs(w2 - w1) < EPS) ? 0 : (storageW - w1) / (w2 - w1);
                return z1 + ratio * (z2 - z1);
            }
        }
        return null;
    }

    /**
     * 根据水位库容曲线，由水位 Z 插值查蓄水量 W。
     *
     * @author 徐旺旺
     * @since 2026/4/15 10:00
     * @param stcd 站点编码
     * @param z 水位（m）
     * @return java.lang.Double
     */
    private Double getStorageByWaterLevel(String stcd, double z) {
        BigDecimal w = stZvarlBService.getW(stcd, BigDecimal.valueOf(z));
        return w != null ? w.doubleValue() : null;
    }

    /* ========================= 结果转换 ========================= */

    /**
     * 将各站流量序列转为 DTO 列表。
     * <p>
     * 闸门关闭（WATER_BALANCE）的站点通过水量平衡 + 水位库容曲线查水位，
     * 其余站点仍通过 ZQ 曲线查水位。
     *
     * @author 徐旺旺
     * @since 2026/4/20 14:00
     */
    private List<CascadeResultDTO> buildResult(Map<String, TreeMap<LocalDateTime, Double>> stationInflows,
                                               Map<String, TreeMap<LocalDateTime, Double>> stationFlows,
                                               Map<String, String> stationModelTypes) {
        List<CascadeResultDTO> results = new ArrayList<>();

        for (Map.Entry<String, TreeMap<LocalDateTime, Double>> entry : stationFlows.entrySet()) {
            String stcd = entry.getKey();
            String modelType = stationModelTypes.getOrDefault(stcd, "UNKNOWN");
            TreeMap<LocalDateTime, Double> outputSeries = entry.getValue();
            TreeMap<LocalDateTime, Double> inputSeries = stationInflows.get(stcd);

            // 水量平衡站点：用水量平衡逐步累计蓄水量 → 水位库容曲线查水位
            boolean isWaterBalance = "WATER_BALANCE".equals(modelType);
            double storage = 0.0;
            if (isWaterBalance) {
                // 尝试取当前实测水位对应的初始蓄水量
                Double initStorage = getInitialStorage(stcd);
                storage = initStorage != null ? initStorage : 0.0;
            }

            LocalDateTime prevTime = null;
            double prevQ = 0.0;
            double prevQin = 0.0;

            for (Map.Entry<LocalDateTime, Double> e : outputSeries.entrySet()) {
                CascadeResultDTO dto = new CascadeResultDTO();
                dto.setObjectsId(stcd);
                dto.setTm(DateUtils.convert(e.getKey()));
                dto.setModelType(modelType);

                double q = e.getValue() != null ? e.getValue() : 0.0;
                double qin = (inputSeries != null && inputSeries.containsKey(e.getKey())) ? inputSeries.get(e.getKey()) : 0.0;
                
                // 返回结果中的 q 统一表示本站入库流量；出库流量仍用于演算和水位反查
                dto.setQ(BigDecimal.valueOf(qin).setScale(3, RoundingMode.HALF_UP).doubleValue());

                if (isWaterBalance) {
                    // 水量平衡累加蓄水量：W += (Qin - Qout) * dt_seconds / 10000（单位转万m³）
                    if (prevTime != null) {
                        long dtSeconds = ChronoUnit.SECONDS.between(prevTime, e.getKey());
                        double avgNetQ = ((prevQin - prevQ) + (qin - q)) / 2.0;
                        storage += avgNetQ * dtSeconds / 10000.0;
                    }
                    Double z = getWaterLevelByStorage(stcd, storage);
                    if (z != null) {
                        dto.setZ(BigDecimal.valueOf(z).setScale(2, RoundingMode.HALF_UP).doubleValue());
                    } else {
                        dto.setZ(0.0);
                        dto.setRemark("该站点无水位库容曲线数据，无法由蓄水量反查水位");
                    }
                } else {
                    Double z = getWaterLevel(stcd, q);
                    if (z != null) {
                        dto.setZ(BigDecimal.valueOf(z).setScale(2, RoundingMode.HALF_UP).doubleValue());
                    } else {
                        dto.setZ(0.0);
                        if (Math.abs(q) < EPS) {
                            dto.setRemark("入流为0，水位取0");
                        } else {
                            dto.setRemark("该站点无水位流量曲线数据，无法由流量反查水位");
                        }
                    }
                }

                prevTime = e.getKey();
                prevQ = q;
                prevQin = qin;
                results.add(dto);
            }
        }
        return results;
    }

    /**
     * 获取站点当前实测水位对应的初始蓄水量（万m³）。
     *
     * @author 徐旺旺
     * @since 2026/4/15 10:00
     * @param stcd 站点编码
     * @return java.lang.Double
     */
    private Double getInitialStorage(String stcd) {
        try {
            LatestRsvrDto latest = stRsvrRService.getLatestByStcd(stcd);
            if (latest != null && latest.getRz() != null) {
                return getStorageByWaterLevel(stcd, latest.getRz().doubleValue());
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    /**
     * 将小时级序列线性插值为指定分钟步长序列。
     *
     * @author 徐旺旺
     * @since 2026/4/15 10:00
     * @param hourlySeries 小时序列
     * @param stepMinutes 目标步长（分钟）
     * @return java.util.TreeMap<java.time.LocalDateTime, java.lang.Double>
     */
    private TreeMap<LocalDateTime, Double> interpolateToMinuteStep(TreeMap<LocalDateTime, Double> hourlySeries,
                                                                    int stepMinutes) {
        TreeMap<LocalDateTime, Double> result = new TreeMap<>();
        if (hourlySeries.size() < 2) {
            result.putAll(hourlySeries);
            return result;
        }

        LocalDateTime[] times = hourlySeries.keySet().toArray(new LocalDateTime[0]);
        double[] values = new double[times.length];
        for (int i = 0; i < times.length; i++) {
            values[i] = hourlySeries.get(times[i]);
        }

        for (int i = 0; i < times.length - 1; i++) {
            long totalMinutes = ChronoUnit.MINUTES.between(times[i], times[i + 1]);
            int steps = (int) (totalMinutes / stepMinutes);
            for (int s = 0; s < steps; s++) {
                LocalDateTime t = times[i].plusMinutes((long) s * stepMinutes);
                double ratio = (double) s / steps;
                double val = values[i] + ratio * (values[i + 1] - values[i]);
                result.put(t, val);
            }
        }
        // 添加最后一个时刻
        result.put(times[times.length - 1], values[values.length - 1]);
        return result;
    }

    /**
     * 通过 ZQ 曲线查水位，异常时返回 null。
     */
    private Double getWaterLevel(String stcd, double flow) {
        try {
            return stZqrlBService.getZByQ(stcd, flow);
        } catch (Exception e) {
            return null;
        }
    }
}