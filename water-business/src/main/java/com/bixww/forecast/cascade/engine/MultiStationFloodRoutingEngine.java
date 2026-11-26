package com.bixww.forecast.cascade.engine;

import com.bixww.forecast.cascade.dto.FloodRoutingRequest;
import com.bixww.forecast.cascade.dto.FloodRoutingResult;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 多电站河道洪水传播引擎。
 * 当前按串联站点实现，后续可在请求对象中扩展为更复杂的拓扑结构。
 */
@Component
public class MultiStationFloodRoutingEngine {

    /** 浮点安全下限，避免除零或极小分母导致数值失真。 */
    private static final double EPS = 1.0E-6D;

    /**
     * 执行整条串联站点链的洪水传播。
     *
     * 处理方式：
     * 1. 校验输入
     * 2. 以根站入流作为当前传播序列
     * 3. 按站点顺序逐站计算
     * 4. 把上一站出流作为下一站入流
     * 5. 汇总全链路质量守恒结果
     */
    public FloodRoutingResult route(FloodRoutingRequest request) {
        // Step-1: 入口校验，确保后续所有计算都建立在完整输入上。
        validate(request);

        // Step-2: 初始化总结果对象，用于承载全链路节点结果与告警。
        FloodRoutingResult result = new FloodRoutingResult();
        // 当前站点的入流序列。首站使用外部给定入流，后续站点逐级接收上游出流。
        List<Double> currentInflow = new ArrayList<Double>(request.getInflowSeries());
        // Step-3: 读取引擎选项，若未传则使用默认参数。
        FloodRoutingRequest.EngineOptions options = defaultOptions(request.getOptions());

        // Step-4: 记录全链路根入流总量，作为整体核算基准。
        double rootInflowTotal = sum(currentInflow);
        result.setCumulativeInflow(rootInflowTotal);

        // Step-5: 按站点顺序串联演算，每一站输出直接成为下一站输入。
        for (FloodRoutingRequest.StationNode stationNode : request.getStationNodes()) {
            // 逐站传播，保证每个节点都在统一规则下完成自动选模与容错处理。
            FloodRoutingResult.NodeRoutingResult nodeResult = simulateNode(stationNode, currentInflow, options, result.getWarnings());
            // 保存本站完整时序结果，供前端展示和追溯。
            result.getNodeResults().add(nodeResult);
            // 将本站出流序列传递给下一站，形成串联洪水传播链。
            currentInflow = extractOutflowSeries(nodeResult);
        }

        // Step-6: 汇总全链路最终结果。若存在节点则取末站为链路出口，否则回退到根入流。
        if (!result.getNodeResults().isEmpty()) {
            FloodRoutingResult.NodeRoutingResult lastNode = result.getNodeResults().get(result.getNodeResults().size() - 1);
            result.setCumulativeOutflow(lastNode.getCumulativeOutflow());
            result.setMassBalanceErrorRate(lastNode.getMassBalanceErrorRate());
            result.setMassBalancePassed(lastNode.isMassBalancePassed());
        } else {
            result.setCumulativeOutflow(rootInflowTotal);
            result.setMassBalanceErrorRate(0.0D);
            result.setMassBalancePassed(true);
        }

        return result;
    }

    private FloodRoutingResult.NodeRoutingResult simulateNode(FloodRoutingRequest.StationNode stationNode,
                                                              List<Double> inflowSeries,
                                                              FloodRoutingRequest.EngineOptions options,
                                                              List<String> warnings) {
        // 单站结果对象，保存该站的逐时演算明细及守恒信息。
        FloodRoutingResult.NodeRoutingResult nodeResult = new FloodRoutingResult.NodeRoutingResult();
        nodeResult.setStationCode(stationNode.getStationCode());
        nodeResult.setStationName(stationNode.getStationName());

        // 若外部未显式传入某些参数，则使用默认配置对象，保证引擎可以在最小参数集下运行。
        FloodRoutingRequest.NodeState state = defaultState(stationNode.getInitialState());
        FloodRoutingRequest.DispatchConfig dispatch = defaultDispatch(stationNode.getDispatch());
        FloodRoutingRequest.MuskingumConfig muskingum = defaultMuskingum(stationNode.getMuskingum());

        // 节点内部状态会随时段推进持续更新。
        double storage = state.getStorage();
        double waterLevel = state.getWaterLevel();
        double previousQin = state.getPreviousQin();
        double previousQout = state.getPreviousQout() > 0.0D ? state.getPreviousQout() : previousQin;

        nodeResult.setInitialStorage(storage);

        // 对本站逐时演算：每个时段都执行自动选模 -> 计算 -> 容错 -> 状态推进。
        for (int i = 0; i < inflowSeries.size(); i++) {
            // 安全读取当前时段入流，自动过滤 null/NaN/Infinity。
            double qin = safeFlow(inflowSeries.get(i));
            // 波动指标用于判断当前时段是否需要切换到更稳定的水量平衡 + 调度模型。
            double deltaQ = Math.abs(previousQout - qin) / Math.max(qin, EPS);
            // 控制节点优先走水量平衡；普通河段在波动平稳时走 Muskingum。
            boolean useWaterBalance = stationNode.isControlNode() || deltaQ > options.getModelSwitchThreshold();

            StepCalc stepCalc;
            if (useWaterBalance) {
                // 控制节点或剧烈波动场景，更适合使用带物理约束的水量平衡 + 调度。
                stepCalc = calculateWithWaterBalance(qin, storage, waterLevel, muskingum.getDt(), dispatch);
                stepCalc.setSelectedModel("WATER_BALANCE");
            } else {
                // 波动平稳的普通河段采用 Muskingum 进行洪峰传播与滞后演算。
                stepCalc = calculateWithMuskingum(qin, previousQin, previousQout, muskingum);
                stepCalc.setSelectedModel("MUSKINGUM");
                // Muskingum 不直接更新库容和水位，因此沿用当前状态。
                stepCalc.setStorage(storage);
                stepCalc.setWaterLevel(waterLevel);
            }

            // 统一容错入口，所有模型的出流都从这里经过限幅、限速和异常兜底。
            double guardedQout = applyGuards(stepCalc.getQout(), qin, previousQout, dispatch.getQMaxLimit(), options.getMaxChangeRate());
                // 标记是否触发了“异常值回退到 Qin”的兜底策略，便于调试与审计。
            boolean fallbackTriggered = Double.compare(guardedQout, qin) == 0
                    && (Double.isNaN(stepCalc.getQout()) || Double.isInfinite(stepCalc.getQout()));

            if (useWaterBalance) {
                // 对控制节点，最终采用统一容错后的出流重新更新状态，保证状态与最终输出一致。
                storage = storage + (qin - guardedQout) * muskingum.getDt();
                if (storage < 0.0D) {
                    // 严禁出现负库容。若发生则强制回退到“来多少放多少”的兜底状态。
                    storage = 0.0D;
                    guardedQout = qin;
                }
                waterLevel = toWaterLevel(storage, dispatch);
            } else {
                storage = stepCalc.getStorage();
                waterLevel = stepCalc.getWaterLevel();
            }

            FloodRoutingResult.TimeStepResult timeStep = new FloodRoutingResult.TimeStepResult();
            timeStep.setStepIndex(i);
            timeStep.setQin(qin);
            timeStep.setQout(guardedQout);
            timeStep.setStorage(storage);
            timeStep.setWaterLevel(waterLevel);
            timeStep.setDeltaQ(deltaQ);
            timeStep.setSelectedModel(stepCalc.getSelectedModel());
            timeStep.setFallbackTriggered(fallbackTriggered);
            timeStep.setNote(useWaterBalance ? "控制节点或波动超阈值，采用水量平衡+调度" : "波动平稳，采用 Muskingum 传播");
            nodeResult.getTimeSteps().add(timeStep);

            // 更新上一时段状态，供下一时段的自动选模与 Muskingum 计算使用。
            previousQin = qin;
            previousQout = guardedQout;
        }

        // 本站时序完成后，统一汇总累计入流/出流与终态指标。
        nodeResult.setFinalStorage(storage);
        nodeResult.setFinalWaterLevel(waterLevel);
        nodeResult.setCumulativeInflow(sum(inflowSeries));
        nodeResult.setCumulativeOutflow(sum(extractOutflowSeries(nodeResult)));

        if (options.isEnableMassBalanceCheck()) {
            // 守恒闭合关系：累计入流 + 初始库容 ≈ 累计出流 + 末时刻库容。
            double denominator = Math.max(nodeResult.getCumulativeInflow() + nodeResult.getInitialStorage(), EPS);
            double balanceGap = Math.abs((nodeResult.getCumulativeInflow() + nodeResult.getInitialStorage())
                    - (nodeResult.getCumulativeOutflow() + nodeResult.getFinalStorage()));
            double errorRate = balanceGap / denominator;
            nodeResult.setMassBalanceErrorRate(errorRate);
            nodeResult.setMassBalancePassed(errorRate <= options.getMassBalanceTolerance());
            if (!nodeResult.isMassBalancePassed()) {
                // 守恒失败时记录告警，但不终止流程，保证链路结果可返回用于诊断。
                warnings.add(buildMassBalanceWarning(stationNode, errorRate, options.getMassBalanceTolerance()));
            }
        }

        return nodeResult;
    }

    private StepCalc calculateWithWaterBalance(double qin,
                                               double storage,
                                               double waterLevel,
                                               double dt,
                                               FloodRoutingRequest.DispatchConfig dispatch) {
        // 水量平衡 + 调度模型更适合库站、闸坝等具有控制行为的节点。
        StepCalc stepCalc = new StepCalc();
        // 调度公式：Qout = clamp(a * Qin + b * (Z - Z0), Qmin, Qmax)
        double rawQout = dispatch.getA() * qin + dispatch.getB() * (waterLevel - dispatch.getZ0());
        double qout = clamp(rawQout, dispatch.getQMin(), dispatch.getQMax());
        // 先按物理平衡更新库容，再由统一容错逻辑做最终出流修正。
        double newStorage = storage + (qin - qout) * dt;
        if (newStorage < 0.0D) {
            // 若理论下泄导致负库容，则直接回退为入流等于出流。
            newStorage = 0.0D;
            qout = qin;
        }

        stepCalc.setQout(qout);
        stepCalc.setStorage(newStorage);
        stepCalc.setWaterLevel(toWaterLevel(newStorage, dispatch));
        return stepCalc;
    }

    private StepCalc calculateWithMuskingum(double qin,
                                            double previousQin,
                                            double previousQout,
                                            FloodRoutingRequest.MuskingumConfig muskingum) {
        // Muskingum 用于描述河道洪水波在传播过程中的平移与削峰。
        StepCalc stepCalc = new StepCalc();
        double dt = muskingum.getDt() > 0.0D ? muskingum.getDt() : 1.0D;
        double denominator = muskingum.getK() - muskingum.getK() * muskingum.getX() + 0.5D * dt;
        if (Math.abs(denominator) < EPS) {
            // 参数退化时直接使用 Qin 作为保底出流，避免数值炸裂。
            stepCalc.setQout(qin);
            return stepCalc;
        }

        // Muskingum 系数法。
        double c0 = (-muskingum.getK() * muskingum.getX() + 0.5D * dt) / denominator;
        double c1 = (muskingum.getK() * muskingum.getX() + 0.5D * dt) / denominator;
        double c2 = (muskingum.getK() - muskingum.getK() * muskingum.getX() - 0.5D * dt) / denominator;
        double qout = c0 * qin + c1 * previousQin + c2 * previousQout;
        stepCalc.setQout(qout);
        return stepCalc;
    }

    private double applyGuards(double candidateQout,
                               double qin,
                               double previousQout,
                               double qMaxLimit,
                               double maxChangeRate) {
        // 所有模型统一走这里，保证最终出流具备生产可用的稳定性和鲁棒性。
        double qout = candidateQout;
        if (Double.isNaN(qout) || Double.isInfinite(qout)) {
            // 数值异常时直接回退到 Qin，保证结果可用且物理上相对保守。
            return qin;
        }

        // 第一道保护：全局物理限幅，禁止负流量和超上限流量。
        qout = clamp(qout, 0.0D, qMaxLimit);

        if (previousQout > EPS) {
            // 第二道保护：控制相邻时段变化率，避免因参数抖动导致尖峰突变。
            double lowerBound = previousQout * (1.0D - maxChangeRate);
            double upperBound = previousQout * (1.0D + maxChangeRate);
            qout = clamp(qout, lowerBound, upperBound);
        }

        if (Double.isNaN(qout) || Double.isInfinite(qout)) {
            return qin;
        }
        return qout;
    }

    private double toWaterLevel(double storage, FloodRoutingRequest.DispatchConfig dispatch) {
        // 当前版本采用线性水位库容关系，便于后续替换成实测曲线或插值函数。
        return dispatch.getStorageToLevelSlope() * storage + dispatch.getStorageToLevelIntercept();
    }

    private List<Double> extractOutflowSeries(FloodRoutingResult.NodeRoutingResult nodeResult) {
        // 将单站逐时结果压缩为出流序列，供下游站点继续传播使用。
        List<Double> series = new ArrayList<Double>();
        for (FloodRoutingResult.TimeStepResult timeStep : nodeResult.getTimeSteps()) {
            series.add(timeStep.getQout());
        }
        return series;
    }

    private double sum(List<Double> series) {
        // 求和前做安全流量处理，屏蔽 null、NaN、Infinity 对累计量的污染。
        double total = 0.0D;
        if (series == null) {
            return total;
        }
        for (Double value : series) {
            total += safeFlow(value);
        }
        return total;
    }

    private String buildMassBalanceWarning(FloodRoutingRequest.StationNode stationNode,
                                           double errorRate,
                                           double tolerance) {
        // 以简洁字符串返回，便于接口直接透传给前端或日志系统。
        return String.format("station=%s mass balance error %.4f exceeds tolerance %.4f",
                stationNode.getStationCode(), errorRate, tolerance);
    }

    private double safeFlow(Double value) {
        // 统一过滤异常数值，避免后续数值运算出现连锁污染。
        if (value == null || Double.isNaN(value) || Double.isInfinite(value)) {
            return 0.0D;
        }
        return value;
    }

    private double clamp(double value, double lowerBound, double upperBound) {
        // 若上界配置小于下界，则自动纠正为下界，避免非法参数导致结果失真。
        double safeUpperBound = upperBound < lowerBound ? lowerBound : upperBound;
        return Math.max(lowerBound, Math.min(value, safeUpperBound));
    }

    private FloodRoutingRequest.EngineOptions defaultOptions(FloodRoutingRequest.EngineOptions options) {
        // 允许外部只传部分配置，缺省时使用引擎默认值。
        return options == null ? new FloodRoutingRequest.EngineOptions() : options;
    }

    private FloodRoutingRequest.NodeState defaultState(FloodRoutingRequest.NodeState state) {
        // 保证初始状态对象始终存在，避免空指针。
        return state == null ? new FloodRoutingRequest.NodeState() : state;
    }

    private FloodRoutingRequest.DispatchConfig defaultDispatch(FloodRoutingRequest.DispatchConfig dispatch) {
        // 保证调度配置对象始终存在，便于统一读取默认值。
        return dispatch == null ? new FloodRoutingRequest.DispatchConfig() : dispatch;
    }

    private FloodRoutingRequest.MuskingumConfig defaultMuskingum(FloodRoutingRequest.MuskingumConfig muskingum) {
        // 保证 Muskingum 参数对象始终存在，缺失时使用默认步长和默认系数。
        return muskingum == null ? new FloodRoutingRequest.MuskingumConfig() : muskingum;
    }

    private void validate(FloodRoutingRequest request) {
        // 统一入参校验，尽早失败，避免演算过程中才暴露缺参问题。
        if (request == null) {
            throw new IllegalArgumentException("flood routing request must not be null");
        }
        if (request.getInflowSeries() == null || request.getInflowSeries().isEmpty()) {
            throw new IllegalArgumentException("inflowSeries must not be empty");
        }
        if (request.getStationNodes() == null || request.getStationNodes().isEmpty()) {
            throw new IllegalArgumentException("stationNodes must not be empty");
        }
    }

    public static void main(String[] args) {
        // main 方法用于脱离 Spring 的本地演示和快速验证。
        MultiStationFloodRoutingEngine engine = new MultiStationFloodRoutingEngine();

        FloodRoutingRequest request = new FloodRoutingRequest();
        request.setInflowSeries(buildDemoInflow());

        FloodRoutingRequest.EngineOptions options = new FloodRoutingRequest.EngineOptions();
        options.setEnableMassBalanceCheck(true);
        options.setModelSwitchThreshold(0.2D);
        options.setMassBalanceTolerance(0.05D);
        request.setOptions(options);

        List<FloodRoutingRequest.StationNode> nodes = new ArrayList<FloodRoutingRequest.StationNode>();
        nodes.add(buildReservoirNode("R001", "上游控制站", true, 120.0D, 275.0D));
        nodes.add(buildRiverNode("R002", "中游河段站"));
        nodes.add(buildRiverNode("R003", "下游河段站"));
        request.setStationNodes(nodes);

        FloodRoutingResult result = engine.route(request);
        printDemoResult(result);
    }

    private static List<Double> buildDemoInflow() {
        // 示例入流过程线，体现一个典型的涨落洪峰过程。
        List<Double> inflow = new ArrayList<Double>();
        inflow.add(180.0D);
        inflow.add(260.0D);
        inflow.add(320.0D);
        inflow.add(450.0D);
        inflow.add(380.0D);
        inflow.add(300.0D);
        inflow.add(220.0D);
        return inflow;
    }

    private static FloodRoutingRequest.StationNode buildReservoirNode(String code,
                                                                      String name,
                                                                      boolean controlNode,
                                                                      double initialStorage,
                                                                      double initialWaterLevel) {
        // 控制站示例：配置较完整的调度参数和初始库容水位。
        FloodRoutingRequest.StationNode node = new FloodRoutingRequest.StationNode();
        node.setStationCode(code);
        node.setStationName(name);
        node.setControlNode(controlNode);

        FloodRoutingRequest.DispatchConfig dispatch = new FloodRoutingRequest.DispatchConfig();
        dispatch.setA(0.78D);
        dispatch.setB(16.0D);
        dispatch.setZ0(270.0D);
        dispatch.setQMin(60.0D);
        dispatch.setQMax(420.0D);
        dispatch.setQMaxLimit(460.0D);
        dispatch.setStorageToLevelSlope(0.015D);
        dispatch.setStorageToLevelIntercept(273.0D);
        node.setDispatch(dispatch);

        FloodRoutingRequest.MuskingumConfig muskingum = new FloodRoutingRequest.MuskingumConfig();
        muskingum.setK(3.0D);
        muskingum.setX(0.2D);
        muskingum.setDt(1.0D);
        node.setMuskingum(muskingum);

        FloodRoutingRequest.NodeState state = new FloodRoutingRequest.NodeState();
        state.setStorage(initialStorage);
        state.setWaterLevel(initialWaterLevel);
        state.setPreviousQin(180.0D);
        state.setPreviousQout(160.0D);
        node.setInitialState(state);
        return node;
    }

    private static FloodRoutingRequest.StationNode buildRiverNode(String code, String name) {
        // 普通河段示例：默认以 Muskingum 为主，调度项仅作为兜底存在。
        FloodRoutingRequest.StationNode node = new FloodRoutingRequest.StationNode();
        node.setStationCode(code);
        node.setStationName(name);
        node.setControlNode(false);

        FloodRoutingRequest.DispatchConfig dispatch = new FloodRoutingRequest.DispatchConfig();
        dispatch.setA(0.90D);
        dispatch.setB(6.0D);
        dispatch.setZ0(100.0D);
        dispatch.setQMin(0.0D);
        dispatch.setQMax(500.0D);
        dispatch.setQMaxLimit(520.0D);
        dispatch.setStorageToLevelSlope(0.01D);
        dispatch.setStorageToLevelIntercept(100.0D);
        node.setDispatch(dispatch);

        FloodRoutingRequest.MuskingumConfig muskingum = new FloodRoutingRequest.MuskingumConfig();
        muskingum.setK(2.5D);
        muskingum.setX(0.25D);
        muskingum.setDt(1.0D);
        node.setMuskingum(muskingum);

        FloodRoutingRequest.NodeState state = new FloodRoutingRequest.NodeState();
        state.setStorage(0.0D);
        state.setWaterLevel(100.0D);
        state.setPreviousQin(150.0D);
        state.setPreviousQout(150.0D);
        node.setInitialState(state);
        return node;
    }

    private static void printDemoResult(FloodRoutingResult result) {
        // 以纯文本方式输出示例结果，便于本地手工检查时序变化是否合理。
        System.out.println("=== Multi Station Flood Routing Demo ===");
        for (FloodRoutingResult.NodeRoutingResult nodeResult : result.getNodeResults()) {
            System.out.println("Station: " + nodeResult.getStationCode() + " - " + nodeResult.getStationName());
            for (FloodRoutingResult.TimeStepResult timeStep : nodeResult.getTimeSteps()) {
                System.out.println(String.format("t=%d model=%s Qin=%.2f Qout=%.2f S=%.2f Z=%.2f",
                        timeStep.getStepIndex(),
                        timeStep.getSelectedModel(),
                        timeStep.getQin(),
                        timeStep.getQout(),
                        timeStep.getStorage(),
                        timeStep.getWaterLevel()));
            }
            System.out.println(String.format("MassBalance passed=%s error=%.4f finalS=%.2f finalZ=%.2f",
                    nodeResult.isMassBalancePassed(),
                    nodeResult.getMassBalanceErrorRate(),
                    nodeResult.getFinalStorage(),
                    nodeResult.getFinalWaterLevel()));
        }
        if (!result.getWarnings().isEmpty()) {
            System.out.println("Warnings: " + result.getWarnings());
        }
    }

    private static class StepCalc {
        /** 当前模型计算得到的候选出流。 */
        private double qout;
        /** 当前模型阶段的库容结果。 */
        private double storage;
        /** 当前模型阶段的水位结果。 */
        private double waterLevel;
        /** 当前时段采用的模型标识。 */
        private String selectedModel;

        public double getQout() {
            return qout;
        }

        public void setQout(double qout) {
            this.qout = qout;
        }

        public double getStorage() {
            return storage;
        }

        public void setStorage(double storage) {
            this.storage = storage;
        }

        public double getWaterLevel() {
            return waterLevel;
        }

        public void setWaterLevel(double waterLevel) {
            this.waterLevel = waterLevel;
        }

        public String getSelectedModel() {
            return selectedModel;
        }

        public void setSelectedModel(String selectedModel) {
            this.selectedModel = selectedModel;
        }
    }
}