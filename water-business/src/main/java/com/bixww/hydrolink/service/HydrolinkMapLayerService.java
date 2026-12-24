package com.bixww.hydrolink.service;

import com.bixww.hydrolink.HydroScope;
import com.bixww.hydrolink.dao.HydrolinkMapLayerDao;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class HydrolinkMapLayerService {

    private final HydrolinkMapLayerDao mapper;

    public HydrolinkMapLayerService(HydrolinkMapLayerDao mapper) {
        this.mapper = mapper;
    }

    public List<Map<String, Object>> listDangerAreas() {
        List<Map<String, Object>> rows = mapper.listDangerAreas();
        List<Map<String, Object>> out = new ArrayList<>(rows.size());
        for (Map<String, Object> row : rows) {
            Map<String, Object> item = new LinkedHashMap<>(row);
            item.put("stnm", row.get("name"));
            out.add(item);
        }
        return out;
    }

    public List<Map<String, Object>> listIslands() {
        return mapper.listIslands();
    }

    public List<Map<String, Object>> listBasins() {
        return mapper.listBasins();
    }

    public List<Map<String, Object>> listWarnInfo() {
        Set<String> stcds = scopedStcds();
        if (stcds != null && stcds.isEmpty()) {
            return Collections.emptyList();
        }
        return mapper.listWarnInfo(stcds);
    }

    public List<Map<String, Object>> listRainStations() {
        Set<String> stcds = scopedStcds();
        if (stcds != null && stcds.isEmpty()) {
            return Collections.emptyList();
        }
        return mapper.listRainStations(stcds);
    }

    public List<Map<String, Object>> listWaterStations() {
        Set<String> stcds = scopedStcds();
        if (stcds != null && stcds.isEmpty()) {
            return Collections.emptyList();
        }
        return mapper.listWaterStations(stcds);
    }

    public Map<String, Object> geocode(String keyword) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("status", "0");
        Map<String, Object> location = new LinkedHashMap<>();
        location.put("lon", 104.12);
        location.put("lat", 30.68);
        location.put("keyWord", StringUtils.hasText(keyword) ? keyword : "示范市");
        result.put("location", location);
        result.put("msg", "ok");
        return result;
    }

    /** 超级管理员返回 null（不限制）；其余返回允许站点集合（可能为空集）。 */
    private Set<String> scopedStcds() {
        if (HydroScope.isUnrestricted()) {
            return null;
        }
        return HydroScope.allowedStcds();
    }
}
