package com.bixww.ss.service;

import com.bixww.hydrolink.HydroScope;
import com.bixww.ss.mapper.SsMapFeatureMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class SsMapFeatureService {

    private final SsMapFeatureMapper mapper;

    public SsMapFeatureService(SsMapFeatureMapper mapper) {
        this.mapper = mapper;
    }

    public List<Map<String, Object>> list(Integer layerCode, String name, String addvcd, String addvnm) {
        List<String> addvcds = scopedAddvcds();
        if (addvcds != null && addvcds.isEmpty()) {
            return new ArrayList<>();
        }
        List<Map<String, Object>> rows = mapper.listScoped(
                layerCode,
                StringUtils.hasText(name) ? name.trim() : null,
                StringUtils.hasText(addvcd) ? addvcd.trim() : null,
                StringUtils.hasText(addvnm) ? addvnm.trim() : null,
                addvcds);
        List<Map<String, Object>> out = new ArrayList<>(rows.size());
        for (Map<String, Object> row : rows) {
            out.add(toView(row));
        }
        return out;
    }

    /** 根据 ABAC 允许测站计算可见行政区（含父级行政区）；null 表示不限制。 */
    private List<String> scopedAddvcds() {
        if (HydroScope.isUnrestricted()) {
            return null;
        }
        Set<String> stcds = HydroScope.allowedStcds();
        if (stcds == null || stcds.isEmpty()) {
            return new ArrayList<>();
        }
        Set<String> addvcds = new LinkedHashSet<>(mapper.listAddvcdByStcds(stcds));
        addvcds.remove(null);
        if (!addvcds.isEmpty()) {
            for (String parent : mapper.listParentAddvcds(addvcds)) {
                if (parent != null) {
                    addvcds.add(parent);
                }
            }
        }
        return new ArrayList<>(addvcds);
    }

    private Map<String, Object> toView(Map<String, Object> row) {
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("id", row.get("id"));
        view.put("layerCode", row.get("layer_code"));
        view.put("featureType", row.get("feature_type"));
        view.put("name", row.get("name"));
        view.put("type", row.get("subtype") != null ? row.get("subtype") : row.get("feature_type"));
        view.put("subtype", row.get("subtype"));
        view.put("addvcd", row.get("addvcd"));
        view.put("addvnm", row.get("addvnm"));
        view.put("area", row.get("addvnm"));
        view.put("lgtd", row.get("lgtd"));
        view.put("lttd", row.get("lttd"));
        view.put("address", row.get("address"));
        view.put("contactUser", row.get("contact_user"));
        view.put("contactNumber", row.get("contact_number"));
        view.put("population", row.get("population"));
        view.put("total", row.get("population"));
        view.put("density", row.get("density"));
        view.put("children", row.get("children"));
        view.put("elderly", row.get("elderly"));
        view.put("featureArea", row.get("area"));
        view.put("extraJson", row.get("extra_json"));
        view.put("status", row.get("status"));
        view.put("remark", row.get("remark"));
        return view;
    }
}
