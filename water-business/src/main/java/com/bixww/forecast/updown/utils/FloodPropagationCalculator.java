package com.bixww.forecast.updown.utils;

import com.bixww.sl.model.StRiverR;
import com.bixww.xcommon.util.DateUtils;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class FloodPropagationCalculator {

    /**
     * 优化后的洪水传播时间计算（处理上下游数据数量不一致的情况）
     * 核心逻辑：通过时间匹配找到合理的上下游数据对，计算时间差后取稳健统计值
     *
     * @param upstreamData 上游监测数据（需包含时间和水位/流量信息）
     * @param downstreamData 下游监测数据
     * @param maxTimeWindow 最大合理时间窗口（毫秒），超过此窗口的匹配视为无效
     * @return 传播时间（毫秒），返回-1表示无有效数据
     */
    public double calculatePropagationTime(List<StRiverR> upstreamData, 
                                         List<StRiverR> downstreamData, 
                                         long maxTimeWindow) {
        // 1. 校验输入数据
        if (upstreamData.isEmpty() || downstreamData.isEmpty()) {
            throw new IllegalArgumentException("上下游数据不能为空");
        }

        // 2. 数据预处理：按时间排序（确保时序正确）
        List<StRiverR> sortedUpstream = upstreamData.stream()
                .sorted(Comparator.comparing(StRiverR::getTm))
                .collect(Collectors.toList());
        List<StRiverR> sortedDownstream = downstreamData.stream()
                .sorted(Comparator.comparing(StRiverR::getTm))
                .collect(Collectors.toList());

        // 3. 时间匹配：为每个上游数据找到时间上最近且在之后的下游数据
        List<Long> timeLags = new ArrayList<>();
        int downstreamIndex = 0; // 下游数据指针（利用排序特性减少遍历）

        for (StRiverR upstream : sortedUpstream) {
            LocalDateTime upstreamTime = DateUtils.parseToLocalDateTime(upstream.getTm());
            Long minDiff = null;

            // 从当前下游指针开始查找（避免重复遍历）
            for (int i = downstreamIndex; i < sortedDownstream.size(); i++) {
                StRiverR downstream = sortedDownstream.get(i);
                LocalDateTime downstreamTime = DateUtils.parseToLocalDateTime(downstream.getTm());

                // 下游时间必须晚于上游时间（洪水顺流传播）
                if (downstreamTime.isAfter(upstreamTime)) {
                    long diff = Duration.between(upstreamTime, downstreamTime).toMillis();
                    
                    // 若在合理时间窗口内，记录最小时间差
                    if (diff <= maxTimeWindow) {
                        minDiff = (minDiff == null || diff < minDiff) ? diff : minDiff;
                    } else {
                        // 超过窗口则跳出（后续数据时间更晚，差更大）
                        break;
                    }
                } else {
                    // 下游时间早于上游，移动指针（后续上游数据时间更晚）
                    downstreamIndex = i + 1;
                }
            }

            // 收集有效时间差
            if (minDiff != null) {
                timeLags.add(minDiff);
            }
        }

        // 4. 处理匹配结果（无有效匹配返回-1）
        if (timeLags.isEmpty()) {
            return -1;
        }

        // 5. 异常值过滤（移除偏离太大的数据，用四分位法）
        List<Long> filteredLags = filterOutliers(timeLags);

        // 6. 用中位数计算最终传播时间（比平均值更稳健，抗异常值）
        return calculateMedian(filteredLags);
    }

    /**
     * 四分位法过滤异常值（IQR方法）
     */
    private List<Long> filterOutliers(List<Long> data) {
        if (data.size() <= 4) {
            return data; // 数据量太少时不过滤
        }

        // 排序并计算四分位
        List<Long> sorted = new ArrayList<>(data);
        Collections.sort(sorted);
        int q1Index = sorted.size() / 4;
        int q3Index = sorted.size() * 3 / 4;
        long q1 = sorted.get(q1Index);
        long q3 = sorted.get(q3Index);
        long iqr = q3 - q1;

        // 保留在 [Q1-1.5*IQR, Q3+1.5*IQR] 范围内的数据
        long lowerBound = q1 - 15 * iqr / 10; // 1.5*IQR
        long upperBound = q3 + 15 * iqr / 10;
        return sorted.stream()
                .filter(lag -> lag >= lowerBound && lag <= upperBound)
                .collect(Collectors.toList());
    }

    /**
     * 计算中位数（稳健统计量）
     */
    private double calculateMedian(List<Long> data) {
        if (data.isEmpty()) {
            return -1;
        }
        Collections.sort(data);
        int n = data.size();
        if (n % 2 == 1) {
            return data.get(n / 2); // 奇数取中间值
        } else {
            return (data.get(n / 2 - 1) + data.get(n / 2)) / 2.0; // 偶数取平均
        }
    }
}
