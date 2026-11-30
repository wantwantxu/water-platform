package com.bixww.meteo.controller;

import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.util.*;

/**
 * 降雨网格：三方气象 API 对接。
 * <p>
 * 数据源任务（彩云/和风/国家气象中心）CRUD + 连接测试（真实调用平台接口，
 * 彩云以经纬点实况为例，返回原始 JSON 供前端预览）。
 * </p>
 */
@Api(tags = "降雨网格-三方气象API")
@RestController
@RequestMapping("/meteo/api")
public class MeteoApiController {

    private static final String TOKEN_MASK = "******";

    @Resource
    private JdbcTemplate jdbcTemplate;

    private final RestTemplate restTemplate = createRestTemplate();

    private static RestTemplate createRestTemplate() {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(3000);
        requestFactory.setReadTimeout(5000);
        return new RestTemplate(requestFactory);
    }

    // ================= 数据源 CRUD =================

    @ApiOperation("数据源任务列表")
    @GetMapping("/list")
    public CommonResult<List<Map<String, Object>>> list() {
        List<Map<String, Object>> sources = jdbcTemplate.queryForList(
                "SELECT id, name, provider, token, cron_expr, bbox, enabled, last_run_time, last_status, create_time"
                        + " FROM ss_meteo_api_source ORDER BY create_time DESC");
        for (Map<String, Object> source : sources) {
            if (source.get("token") != null) {
                source.put("token", TOKEN_MASK);
            }
        }
        return CommonResult.success(sources);
    }

    @ApiOperation("保存数据源任务")
    @PostMapping("/save")
    public CommonResult<Integer> save(@RequestBody Map<String, Object> src) {
        String id = str(src.get("id"));
        boolean exists = false;
        if (!id.isEmpty()) {
            exists = !jdbcTemplate.queryForList("SELECT id FROM ss_meteo_api_source WHERE id = ?", id).isEmpty();
        }
        if (exists) {
            String token = str(src.get("token"));
            if (token.isEmpty() || TOKEN_MASK.equals(token)) {
                List<String> tokens = jdbcTemplate.queryForList(
                        "SELECT token FROM ss_meteo_api_source WHERE id = ?", String.class, id);
                if (!tokens.isEmpty()) {
                    token = tokens.get(0);
                }
            }
            jdbcTemplate.update("UPDATE ss_meteo_api_source SET name=?, provider=?, token=?, cron_expr=?, bbox=?, enabled=? WHERE id=?",
                    str(src.get("name")), str(src.get("provider")), token,
                    str(src.getOrDefault("cronExpr", "0 0/15 * * * ?")), str(src.get("bbox")),
                    intVal(src.get("enabled"), 1), id);
            return CommonResult.success(1);
        }
        String newId = "ms_" + UUID.randomUUID().toString().replace("-", "");
        jdbcTemplate.update("INSERT INTO ss_meteo_api_source (id, name, provider, token, cron_expr, bbox, enabled, last_status) VALUES (?,?,?,?,?,?,?,?)",
                newId, str(src.get("name")), str(src.get("provider")), str(src.get("token")),
                str(src.getOrDefault("cronExpr", "0 0/15 * * * ?")), str(src.get("bbox")),
                intVal(src.get("enabled"), 1), "pending");
        return CommonResult.success(1);
    }

    @ApiOperation("删除数据源任务")
    @PostMapping("/delete")
    public CommonResult<Integer> delete(@RequestBody Map<String, Object> src) {
        jdbcTemplate.update("DELETE FROM ss_meteo_api_source WHERE id = ?", str(src.get("id")));
        return CommonResult.success(1);
    }

    @ApiOperation("启用/暂停任务")
    @PostMapping("/toggle")
    public CommonResult<Integer> toggle(@RequestBody Map<String, Object> src) {
        jdbcTemplate.update("UPDATE ss_meteo_api_source SET enabled = ? WHERE id = ?",
                intVal(src.get("enabled"), 0), str(src.get("id")));
        return CommonResult.success(1);
    }

    // ================= 连接测试 =================

    @ApiOperation("测试连接并预览数据（真实调用平台接口）")
    @PostMapping("/test")
    public CommonResult<Map<String, Object>> test(@RequestBody Map<String, Object> src) {
        String provider = str(src.get("provider"));
        String token = str(src.get("token"));
        String bbox = str(src.get("bbox"));
        Map<String, Object> ret = new LinkedHashMap<>();
        try {
            String url;
            HttpHeaders headers = new HttpHeaders();
            switch (provider) {
                case "caiyun":
                    // 彩云 v2.6：取 bbox 中心点实况（真实调用，token 由用户提供）
                    double[] c = parseCenter(bbox);
                    url = String.format("https://api.caiyunapp.com/v2.6/%s/%f,%f/realtime", token, c[0], c[1]);
                    break;
                case "qweather":
                    // 和风天气：格点实况（需要公网可达）
                    double[] q = parseCenter(bbox);
                    url = String.format("https://devapi.qweather.com/v7/grid-weather/now?location=%f,%f&key=%s", q[0], q[1], token);
                    break;
                case "nmic":
                    ret.put("ok", false);
                    ret.put("message", "国家气象信息中心(CIMISS)为内网专线接口，请配置网络通道后使用");
                    ret.put("httpStatus", "N/A");
                    return CommonResult.success(ret);
                default:
                    ret.put("ok", false);
                    ret.put("message", "未知平台: " + provider);
                    return CommonResult.success(ret);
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
        return CommonResult.success(ret);
    }

    /** bbox "[lon1,lat1,lon2,lat2]" 取中心；非法时回默认武汉点 */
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
