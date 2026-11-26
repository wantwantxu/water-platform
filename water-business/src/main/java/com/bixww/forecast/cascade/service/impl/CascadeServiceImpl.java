package com.bixww.forecast.cascade.service.impl;

import com.bixww.forecast.cascade.dto.CascadeResultDTO;
import com.bixww.forecast.cascade.dto.MuskingumParams;
import com.bixww.forecast.cascade.model.SsFcstReachRel;
import com.bixww.forecast.cascade.query.CascadeQuery;
import com.bixww.forecast.cascade.service.CascadeService;
import com.bixww.forecast.cascade.service.SsFcstReachRelService;
import com.bixww.forecast.objects.config.ForecastModelType;
import com.bixww.forecast.objects.mapper.SsFcstPlanParamsMapper;
import com.bixww.forecast.objects.model.SsFcstPlanParams;
import com.bixww.forecast.xaj.hydrologicalModel.RunoffConcentrationResult;
import com.bixww.forecast.xaj.service.XajModelService;
import com.bixww.sl.dto.LatestRsvrDto;
import com.bixww.sl.service.StRsvrRService;
import com.bixww.sl.service.StZqrlBService;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import com.bixww.xcommon.util.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 梯级洪水演算服务实现类（按要求：传入起始断面序列 -> Muskingum 逐级推进 -> 计算水位）
 */
@Service
public class CascadeServiceImpl implements CascadeService {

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

    @Override
    public List<CascadeResultDTO> getResult(CascadeQuery query) {
        return runCascadeForecast(query);
    }

    /** 均匀分布 */
    private static List<Double> uniformDistribution(double total, int hours) {
        if (hours <= 0) {
            return new ArrayList<>();
        }
        double perHour = total / hours;
        List<Double> list = new ArrayList<>();
        for (int i = 0; i < hours; i++) list.add(perHour);
        return list;
    }
    /**
     * 执行梯级预报（输入：起始断面的 t->Q 序列；按拓扑顺序推进 Muskingum；输出：每站 t->Q、t->Z）
     */
    public List<CascadeResultDTO> runCascadeForecast(CascadeQuery query) {
        String rootObjectsId = query.getRootObjectsId();
        Integer planId = query.getPlanId();
        Integer durationHours = query.getDurationHours() != null ? query.getDurationHours() : 24;

        // 1️⃣ 构造起始断面入流序列
        TreeMap<LocalDateTime, Double> inflowMap = buildRootInflowSeries(query, durationHours);

        // 2️⃣ 获取梯级拓扑
        List<SsFcstReachRel> relations = ssFcstReachRelService.listDownstreamStcd(rootObjectsId);
        Map<String, List<String>> graph = buildReachGraph(relations);
        List<String> sortedStations = topoSort(graph, rootObjectsId);

        // 3️⃣ 执行级联计算
        Map<String, TreeMap<LocalDateTime, Double>> allSeries =
                runCascadeRouting(rootObjectsId, inflowMap, sortedStations, relations, planId);

        // 4️⃣ 转换结果为 DTO
        return convertSeriesToDTOs(allSeries);
    }

    /**
     * 构造起始断面入流序列（支持用户输入 t0 初始流量 + 平滑过渡）
     */
    private TreeMap<LocalDateTime, Double> buildRootInflowSeries(CascadeQuery query, int durationHours) {
        TreeMap<LocalDateTime, Double> inflow = new TreeMap<>();
        LocalDateTime start = LocalDateTime.now().withMinute(0).withSecond(0).withNano(0);

        Double initialFlow = query.getInitialFlow(); // 用户输入 t0
        double totalRainfall = query.getTotalRainfall() != null ? query.getTotalRainfall() : 0.0;

        // 生成默认均匀降雨产流序列（不包括 t0）
        List<Double> defaultSeries = uniformDistribution(totalRainfall, Math.max(durationHours - 1, 0));

        // 获取起始断面基流
        LatestRsvrDto rsvrDto = stRsvrRService.getLatestByStcd(query.getRootObjectsId());
        BigDecimal baseflow = null != rsvrDto ? rsvrDto.getOtq() : BigDecimal.ZERO;

        // 生成 XAJ 产流序列
        RunoffConcentrationResult xajResult = xajModelService.runXajForecast(null, defaultSeries);
        RunoffConcentrationResult withBaseflow = (xajResult != null) ? xajResult.addBaseflow(baseflow.doubleValue(), 0.98) : null;

        // 构建完整序列
        for (int i = 0; i < durationHours; i++) {
            LocalDateTime t = start.plusHours(i);
            double q;

            if (i == 0 && initialFlow != null) {
                // t0 用用户输入
                q = initialFlow;
            } else {
                // t1-tN 平滑过渡
                double prev = inflow.getOrDefault(start.plusHours(i - 1), 0.0);
                double increment = (withBaseflow != null && withBaseflow.Q != null && i - 1 < withBaseflow.Q.length)
                        ? withBaseflow.Q[i - 1] : 0.0;

                // 平滑系数 alpha，可根据实际调节（0.8-0.95）
                double alpha = 0.9;
                q = prev * alpha + increment * (1 - alpha);
            }

            inflow.put(t, q);
        }

        return inflow;
    }



    /**
     * 构造梯级拓扑图
     */
    private Map<String, List<String>> buildReachGraph(List<SsFcstReachRel> relations) {
        Map<String, List<String>> graph = new HashMap<>();
        for (SsFcstReachRel r : relations) {
            if (r.getUpstreamStcd() == null || r.getDownstreamStcd() == null) continue;
            graph.computeIfAbsent(r.getUpstreamStcd(), k -> new ArrayList<>()).add(r.getDownstreamStcd());
        }
        return graph;
    }

    /**
     * 执行 Muskingum 路由并生成所有断面序列
     */
    private Map<String, TreeMap<LocalDateTime, Double>> runCascadeRouting(
            String rootObjectsId,
            TreeMap<LocalDateTime, Double> inflowMap,
            List<String> sortedStations,
            List<SsFcstReachRel> relations,
            Integer planId
    ) {
        Map<String, TreeMap<LocalDateTime, Double>> stationOutflow = new HashMap<>();
        stationOutflow.put(rootObjectsId, inflowMap);

        MuskingumParams params = getMuskingumParams(planId);

        for (String stId : sortedStations) {
            if (stId.equals(rootObjectsId)) continue;
            TreeMap<LocalDateTime, Double> inSeries = buildInflowFromUpstreams(relations, stId, stationOutflow);
            if (inSeries == null || inSeries.isEmpty()) continue;

            // 运行 Muskingum 路由
            TreeMap<LocalDateTime, Double> outSeries = runMuskingum(params, inSeries);
            // 获取该站点的当前实测基流（m³/s）
            LatestRsvrDto rsvrDto = stRsvrRService.getLatestByStcd(stId);
            double baseflow = null != rsvrDto ? rsvrDto.getOtq().doubleValue() : 0;
            // 平滑参数
            double alpha = 0.98;

            // 为该断面出流序列叠加基流（逐时）
            TreeMap<LocalDateTime, Double> outWithBaseflow = new TreeMap<>();
            for (Map.Entry<LocalDateTime, Double> e : outSeries.entrySet()) {
                double q = e.getValue() * alpha + baseflow * (1 - alpha);
                outWithBaseflow.put(e.getKey(), q);
            }
            // 更新结果集合
            stationOutflow.put(stId, outWithBaseflow);

        }
        return stationOutflow;
    }

    /**
     * 序列集合转 DTO 列表
     */
    private List<CascadeResultDTO> convertSeriesToDTOs(Map<String, TreeMap<LocalDateTime, Double>> allSeries) {
        List<CascadeResultDTO> results = new ArrayList<>();
        for (Map.Entry<String, TreeMap<LocalDateTime, Double>> entry : allSeries.entrySet()) {
            String stId = entry.getKey();
            TreeMap<LocalDateTime, Double> series = entry.getValue();
            if (series == null) continue;

            for (Map.Entry<LocalDateTime, Double> e : series.entrySet()) {
                if (e == null || e.getKey() == null) continue;
                CascadeResultDTO dto = new CascadeResultDTO();
                dto.setObjectsId(stId);
                dto.setTm(DateUtils.convert(e.getKey()));

                Double qValue = e.getValue();
                dto.setQ(qValue != null ? BigDecimal.valueOf(qValue).setScale(3, RoundingMode.HALF_UP).doubleValue() : 0.0);

                Double zValue = null;
                if (qValue != null) {
                    try {
                        zValue = stZqrlBService.getZByQ(stId, qValue);
                    } catch (Exception ignore) {
                    }
                }
                dto.setZ(zValue != null ? BigDecimal.valueOf(zValue).setScale(2, RoundingMode.HALF_UP).doubleValue() : 0.0);

                results.add(dto);
            }
        }
        return results;
    }




    /**
     * 从当前站点的直接上游出流序列构建当前站点的入流序列（考虑各上游的 attenuationCoeff）
     * 假设所有时序在相同时间点对齐；若时间点不一致，这里简单做“按相同 key 求和”，更复杂的插值/对齐请在外部预处理。
     */
    private TreeMap<LocalDateTime, Double> buildInflowFromUpstreams(
            List<SsFcstReachRel> relations,
            String stId,
            Map<String, TreeMap<LocalDateTime, Double>> stationOutflow) {

        TreeMap<LocalDateTime, Double> inSeries = new TreeMap<>();

        // 遍历所有关系，找到指向当前站点的上游关系
        for (SsFcstReachRel rel : relations) {
            if (!stId.equals(rel.getDownstreamStcd())) continue;

            String upSt = rel.getUpstreamStcd();
            double coeff = rel.getAttenuationCoeff() == null ? 1.0 : rel.getAttenuationCoeff();

            TreeMap<LocalDateTime, Double> upOut = stationOutflow.get(upSt);
            if (upOut == null || upOut.isEmpty()) continue;

            // 按时间点相加（乘以衰减系数）
            for (Map.Entry<LocalDateTime, Double> entry : upOut.entrySet()) {
                LocalDateTime t = entry.getKey();
                Double q = entry.getValue() * coeff;
                inSeries.merge(t, q, Double::sum);
            }
        }

        return inSeries;
    }

    /** ========================= 🧩 Muskingum 模型（按序列） ========================= **/
    private TreeMap<LocalDateTime, Double> runMuskingum(MuskingumParams p,
                                                        TreeMap<LocalDateTime, Double> inflowSeries) {
        TreeMap<LocalDateTime, Double> result = new TreeMap<>();
        if (inflowSeries == null || inflowSeries.isEmpty()) return result;

        double K = p.getK();
        double X = p.getX();
        double dt = p.getDt();

        // 防护：参数有效性检查（避免除零）
        double denom = (K - K * X + 0.5 * dt);
        if (Math.abs(denom) < 1e-9) {
            // 若参数不合法，直接把入流原样作为出流（退化情况）
            result.putAll(inflowSeries);
            return result;
        }

        double C0 = (-K * X + 0.5 * dt) / denom;
        double C1 = (K * X + 0.5 * dt) / denom;
        double C2 = (K - K * X - 0.5 * dt) / denom;

        // 假设时间序列已经按升序排列
        LocalDateTime[] times = inflowSeries.keySet().toArray(new LocalDateTime[0]);
        if (times.length == 0) return result;

        // 初始条件：将第一个入流作为初始出流（可根据需要改成其他初始条件）
        double prevI = inflowSeries.get(times[0]);
        double prevO = prevI;
        result.put(times[0], prevO);

        for (int i = 1; i < times.length; i++) {
            double I_t = inflowSeries.get(times[i]);
            double O_t = C0 * I_t + C1 * prevI + C2 * prevO;
            result.put(times[i], O_t);
            prevI = I_t;
            prevO = O_t;
        }

        return result;
    }

    /** 获取 Muskingum 参数（从方案参数表中） */
    public MuskingumParams getMuskingumParams(Integer planId) {
        List<SsFcstPlanParams> list = ssFcstPlanParamsMapper.selectList(
                new QueryWrapperX<SsFcstPlanParams>()
                        .eqIfPresent("plan_id", planId)
                        .eq("model_id", ForecastModelType.MUSKINGUM.getId())
        );

        MuskingumParams params = new MuskingumParams();
        for (SsFcstPlanParams p : list) {
            String name = p.getParamsName().toLowerCase();
            String value = p.getParamsValue();
            if (value == null || value.isEmpty()) continue;
            switch (name) {
                case "k":
                    params.setK(Double.parseDouble(value));
                    break;
                case "x":
                    params.setX(Double.parseDouble(value));
                    break;
                case "dt":
                    params.setDt(Double.parseDouble(value));
                    break;
            }
        }
        return params;
    }

    /** 构建拓扑关系图（上游 -> 下游 列表） */
    private Map<String, List<String>> buildGraph(List<SsFcstReachRel> relations) {
        Map<String, List<String>> graph = new HashMap<>();
        for (SsFcstReachRel rel : relations) {
            graph.computeIfAbsent(rel.getUpstreamStcd(), k -> new ArrayList<>())
                    .add(rel.getDownstreamStcd());
        }
        return graph;
    }

    /** 简单拓扑排序（广度优先，从 root 开始，结果按发现顺序） */
    private List<String> topoSort(Map<String, List<String>> graph, String root) {
        List<String> result = new ArrayList<>();
        Queue<String> queue = new LinkedList<>();
        queue.add(root);
        while (!queue.isEmpty()) {
            String current = queue.poll();
            if (!result.contains(current)) result.add(current);
            List<String> downs = graph.get(current);
            if (downs != null) {
                for (String d : downs) {
                    if (!result.contains(d)) queue.add(d);
                }
            }
        }
        return result;
    }
}
