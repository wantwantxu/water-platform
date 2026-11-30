package com.bixww.threshold.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.bixww.threshold.vo.BasinThresholdVO;
import com.bixww.ss.mapper.SsBasinMapper;
import com.bixww.ss.mapper.SsBasinRainStationWeightMapper;
import com.bixww.ss.model.SsBasin;
import com.bixww.ss.model.SsBasinRainStationWeight;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.AbstractMap;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 流域站点数批量装配：替代前端逐行反查，两次批量查询完成 basinId/stationCount 填充
 */
@Service
public class BasinStationCountService {

    @Resource
    private SsBasinMapper ssBasinMapper;
    @Resource
    private SsBasinRainStationWeightMapper weightMapper;

    public void enrich(List<BasinThresholdVO> vos) {
        if (CollectionUtils.isEmpty(vos)) {
            return;
        }

        List<String> basinCodes = vos.stream()
                .map(BasinThresholdVO::getStcd)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (basinCodes.isEmpty()) {
            return;
        }

        List<SsBasin> basins = ssBasinMapper.selectList(
                new LambdaQueryWrapper<SsBasin>().in(SsBasin::getBasinCode, basinCodes));
        Map<String, String> basinIdByCode = basins.stream()
                .collect(Collectors.toMap(SsBasin::getBasinCode, SsBasin::getId, (a, b) -> a));

        List<String> basinIds = basins.stream()
                .map(SsBasin::getId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        Map<String, Long> countByBasinId = basinIds.isEmpty()
                ? Collections.emptyMap()
                : weightMapper.selectMaps(new QueryWrapper<SsBasinRainStationWeight>()
                        // 不用 camelCase 别名：PostgreSQL 会折成小写，row.get("basinId") 取不到
                        .select("basin_id", "COUNT(*) AS cnt")
                        .in("basin_id", basinIds)
                        .groupBy("basin_id"))
                .stream()
                .map(this::toCountEntry)
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a));

        vos.forEach(vo -> {
            String basinId = basinIdByCode.get(vo.getStcd());
            vo.setBasinId(basinId);
            vo.setStationCount(basinId == null ? 0 : countByBasinId.getOrDefault(basinId, 0L).intValue());
        });
    }

    private Map.Entry<String, Long> toCountEntry(Map<String, Object> row) {
        if (row == null || row.isEmpty()) {
            return null;
        }
        Object idObj = firstNonNull(row, "basin_id", "basinId", "basinid");
        if (idObj == null) {
            return null;
        }
        String basinId = String.valueOf(idObj).trim();
        if (basinId.isEmpty() || "null".equalsIgnoreCase(basinId)) {
            return null;
        }
        Object cntObj = firstNonNull(row, "cnt", "CNT", "count");
        long cnt = 0L;
        if (cntObj instanceof Number) {
            cnt = ((Number) cntObj).longValue();
        } else if (cntObj != null) {
            try {
                cnt = Long.parseLong(String.valueOf(cntObj));
            } catch (NumberFormatException ignored) {
                cnt = 0L;
            }
        }
        return new AbstractMap.SimpleImmutableEntry<>(basinId, cnt);
    }

    private static Object firstNonNull(Map<String, Object> row, String... keys) {
        for (String key : keys) {
            if (row.containsKey(key) && row.get(key) != null) {
                return row.get(key);
            }
        }
        // 兜底：忽略大小写匹配
        for (Map.Entry<String, Object> e : row.entrySet()) {
            if (e.getKey() == null || e.getValue() == null) {
                continue;
            }
            for (String key : keys) {
                if (e.getKey().equalsIgnoreCase(key)) {
                    return e.getValue();
                }
            }
        }
        return null;
    }
}
