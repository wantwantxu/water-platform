package com.bixww.meteo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bixww.meteo.mapper.MeteoApiSourceMapper;
import com.bixww.meteo.model.MeteoApiSource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class MeteoApiService {

    private static final String TOKEN_MASK = "******";

    private final MeteoApiSourceMapper sourceMapper;
    private final RestTemplate restTemplate = createRestTemplate();

    public MeteoApiService(MeteoApiSourceMapper sourceMapper) {
        this.sourceMapper = sourceMapper;
    }

    private static RestTemplate createRestTemplate() {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(3000);
        requestFactory.setReadTimeout(5000);
        return new RestTemplate(requestFactory);
    }

    public List<Map<String, Object>> list() {
        List<MeteoApiSource> sources = sourceMapper.selectList(
                new LambdaQueryWrapper<MeteoApiSource>().orderByAsc(MeteoApiSource::getId));
        List<Map<String, Object>> out = new ArrayList<>(sources.size());
        for (MeteoApiSource source : sources) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", source.getId());
            row.put("name", source.getName());
            row.put("provider", source.getProvider());
            row.put("token", source.getToken() != null ? TOKEN_MASK : null);
            row.put("cron_expr", source.getCronExpr());
            row.put("bbox", source.getBbox());
            row.put("enabled", source.getEnabled());
            row.put("last_status", source.getLastStatus());
            out.add(row);
        }
        return out;
    }

    public int save(Map<String, Object> src) {
        String id = str(src.get("id"));
        MeteoApiSource existing = id.isEmpty() ? null : sourceMapper.selectById(id);
        if (existing != null) {
            String token = str(src.get("token"));
            if (token.isEmpty() || TOKEN_MASK.equals(token)) {
                token = existing.getToken();
            }
            MeteoApiSource update = new MeteoApiSource();
            update.setId(id);
            update.setName(str(src.get("name")));
            update.setProvider(str(src.get("provider")));
            update.setToken(token);
            update.setCronExpr(str(src.getOrDefault("cronExpr", "0 0/15 * * * ?")));
            update.setBbox(str(src.get("bbox")));
            update.setEnabled(intVal(src.get("enabled"), 1));
            sourceMapper.updateById(update);
            return 1;
        }
        MeteoApiSource insert = new MeteoApiSource();
        insert.setId("ms_" + UUID.randomUUID().toString().replace("-", ""));
        insert.setName(str(src.get("name")));
        insert.setProvider(str(src.get("provider")));
        insert.setToken(str(src.get("token")));
        insert.setCronExpr(str(src.getOrDefault("cronExpr", "0 0/15 * * * ?")));
        insert.setBbox(str(src.get("bbox")));
        insert.setEnabled(intVal(src.get("enabled"), 1));
        insert.setLastStatus("pending");
        sourceMapper.insert(insert);
        return 1;
    }

    public int delete(Map<String, Object> src) {
        String id = str(src.get("id"));
        return id.isEmpty() ? 0 : sourceMapper.deleteById(id);
    }

    public int toggle(Map<String, Object> src) {
        String id = str(src.get("id"));
        if (id.isEmpty()) {
            return 0;
        }
        MeteoApiSource update = new MeteoApiSource();
        update.setId(id);
        update.setEnabled(intVal(src.get("enabled"), 0));
        return sourceMapper.updateById(update);
    }

    public Map<String, Object> test(Map<String, Object> src) {
        String provider = str(src.get("provider"));
        String token = str(src.get("token"));
        String bbox = str(src.get("bbox"));
        Map<String, Object> ret = new LinkedHashMap<>();
        try {
            String url;
            HttpHeaders headers = new HttpHeaders();
            switch (provider) {
                case "caiyun":
                    double[] c = parseCenter(bbox);
                    url = String.format("https://api.caiyunapp.com/v2.6/%s/%f,%f/realtime", token, c[0], c[1]);
                    break;
                case "qweather":
                    double[] q = parseCenter(bbox);
                    url = String.format("https://devapi.qweather.com/v7/grid-weather/now?location=%f,%f&key=%s", q[0], q[1], token);
                    break;
                case "nmic":
                    ret.put("ok", false);
                    ret.put("message", "国家气象信息中心(CIMISS)为内网专线接口，请配置网络通道后使用");
                    ret.put("httpStatus", "N/A");
                    return ret;
                default:
                    ret.put("ok", false);
                    ret.put("message", "未知平台: " + provider);
                    return ret;
            }
            ResponseEntity<String> resp = restTemplate.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), String.class);
            ret.put("ok", resp.getStatusCode().is2xxSuccessful());
            ret.put("httpStatus", resp.getStatusCodeValue() + " " + resp.getStatusCode().getReasonPhrase());
            ret.put("url", token.isEmpty() ? url : url.replace(token, "***"));
            ret.put("body", resp.getBody());
        } catch (Exception e) {
            ret.put("ok", false);
            ret.put("message", "请求失败: " + e.getMessage());
        }
        return ret;
    }

    private double[] parseCenter(String bbox) {
        try {
            String s = bbox.replace("[", "").replace("]", "").trim();
            String[] parts = s.split(",");
            if (parts.length >= 4) {
                double lon1 = Double.parseDouble(parts[0].trim());
                double lat1 = Double.parseDouble(parts[1].trim());
                double lon2 = Double.parseDouble(parts[2].trim());
                double lat2 = Double.parseDouble(parts[3].trim());
                return new double[]{(lon1 + lon2) / 2, (lat1 + lat2) / 2};
            }
        } catch (Exception ignored) {
        }
        return new double[]{114.3, 30.6};
    }

    private static String str(Object o) {
        return o == null ? "" : String.valueOf(o);
    }

    private static int intVal(Object o, int def) {
        try {
            return o == null ? def : Integer.parseInt(str(o));
        } catch (Exception e) {
            return def;
        }
    }
}
