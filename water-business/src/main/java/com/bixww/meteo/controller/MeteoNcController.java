package com.bixww.meteo.controller;

import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.io.File;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 降雨网格：本地 NetCDF(.nc) 文件解析引擎。
 * <p>
 * 规则（目录/命名正则/变量/时间维度）持久化于 ss_meteo_nc_rule；
 * 解析基于 ucar cdm-core 读取文件元信息与网格规模，结果落 ss_meteo_nc_log。
 * 支持目录扫描批量解析与单文件立即解析。
 * </p>
 */
@Slf4j
@Api(tags = "降雨网格-本地NC解析")
@RestController
@RequestMapping("/meteo/nc")
public class MeteoNcController {

    @Resource
    private JdbcTemplate jdbcTemplate;

    // ================= 规则 =================

    @ApiOperation("读取解析规则（单行）")
    @GetMapping("/rule")
    public CommonResult<Map<String, Object>> getRule() {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT enabled, base_path, sub_path, file_regex, var_name, time_dim, crs, resample, update_time"
                        + " FROM ss_meteo_nc_rule WHERE id='default'");
        if (rows.isEmpty()) {
            jdbcTemplate.update("INSERT INTO ss_meteo_nc_rule (id) VALUES ('default')");
            return getRule();
        }
        return CommonResult.success(rows.get(0));
    }

    @ApiOperation("保存解析规则")
    @PostMapping("/rule")
    public CommonResult<Integer> saveRule(@RequestBody Map<String, Object> rule) {
        jdbcTemplate.update(
                "UPDATE ss_meteo_nc_rule SET enabled=?, base_path=?, sub_path=?, file_regex=?, var_name=?, time_dim=?, crs=?, resample=?, update_time=now()"
                        + " WHERE id='default'",
                intVal(rule.get("enabled"), 1),
                str(rule.getOrDefault("basePath", "/data/meteo/")),
                str(rule.getOrDefault("subPath", "grid_rainfall/cma/")),
                str(rule.getOrDefault("fileRegex", "^Z_NAFP_C_BABJ_(\\d{8})(\\d{6})_P_.*\\.nc$")),
                str(rule.getOrDefault("varName", "tp")),
                str(rule.getOrDefault("timeDim", "time")),
                str(rule.getOrDefault("crs", "4326")),
                str(rule.getOrDefault("resample", "nearest")));
        return CommonResult.success(1);
    }

    // ================= 解析 =================

    @Data
    public static class ParseResult {
        private String fileName;
        private Long gridCount;
        private Boolean status;
        private String message;
        private String dataTime;
        private Map<String, Object> meta = new LinkedHashMap<>();
    }

    @ApiOperation("立即解析单个文件（服务端绝对路径）")
    @PostMapping("/parse")
    public CommonResult<ParseResult> parse(@RequestBody Map<String, String> body) {
        String path = body == null ? null : body.get("path");
        if (path == null || path.trim().isEmpty()) {
            return CommonResult.failed("请提供文件路径");
        }
        try {
            Map<String, Object> rule = getRule().getResult();
            File root = new File(str(rule.get("base_path")) + str(rule.get("sub_path"))).getCanonicalFile();
            File file = new File(path.trim()).getCanonicalFile();
            if (!file.getPath().startsWith(root.getPath() + File.separator)
                    || !file.getName().toLowerCase(Locale.ROOT).endsWith(".nc") || !file.isFile()) {
                return CommonResult.failed("文件不在解析目录内或不是有效的NC文件");
            }
            ParseResult result = parseFile(file, rule);
            log(result);
            return CommonResult.success(result);
        } catch (Exception e) {
            return CommonResult.failed("文件路径校验失败: " + e.getMessage());
        }
    }

    @ApiOperation("扫描规则目录并解析全部匹配的 .nc 文件")
    @PostMapping("/scan")
    public CommonResult<List<ParseResult>> scan() {
        Map<String, Object> rule = getRule().getResult();
        String dir = str(rule.get("base_path")) + str(rule.get("sub_path"));
        File root = new File(dir);
        if (!root.isDirectory()) {
            return CommonResult.failed("目录不存在: " + dir);
        }
        Pattern pattern;
        try {
            pattern = Pattern.compile(str(rule.get("file_regex")));
        } catch (Exception e) {
            return CommonResult.failed("文件名正则非法: " + e.getMessage());
        }
        List<ParseResult> results = new ArrayList<>();
        File[] files = root.listFiles((d, n) -> n.toLowerCase().endsWith(".nc"));
        if (files != null) {
            for (File f : files) {
                if (!pattern.matcher(f.getName()).matches()) {
                    continue;
                }
                ParseResult r = parseFile(f, rule);
                log(r);
                results.add(r);
            }
        }
        return CommonResult.success(results);
    }

    @ApiOperation("解析日志列表")
    @GetMapping("/logs")
    public CommonResult<List<Map<String, Object>>> logs() {
        return CommonResult.success(jdbcTemplate.queryForList(
                "SELECT id, file_name, grid_count, status, message, data_time, parse_time"
                        + " FROM ss_meteo_nc_log ORDER BY parse_time DESC LIMIT 100"));
    }

    // ================= 内部：ucar 解析 =================

    private ParseResult parseFile(File file, Map<String, Object> rule) {
        ParseResult result = new ParseResult();
        result.setFileName(file.getName());
        ucar.nc2.NetcdfFile nc = null;
        try {
            nc = ucar.nc2.NetcdfFile.open(file.getAbsolutePath());
            // 命名正则提取时间戳
            String regex = str(rule.get("file_regex"));
            try {
                Matcher m = Pattern.compile(regex).matcher(file.getName());
                if (m.find()) {
                    StringBuilder ts = new StringBuilder();
                    for (int i = 1; i <= m.groupCount(); i++) {
                        if (m.group(i) != null) {
                            ts.append(m.group(i));
                        }
                    }
                    result.setDataTime(ts.length() >= 14 ? ts.substring(0, 14) : ts.toString());
                }
            } catch (Exception ignored) {
            }
            String varName = str(rule.get("var_name"));
            ucar.nc2.Variable var = nc.findVariable(varName);
            if (var == null) {
                result.setStatus(false);
                StringBuilder vars = new StringBuilder();
                for (ucar.nc2.Variable v : nc.getVariables()) { vars.append(v.getShortName()).append(" "); }
                result.setMessage("变量 [" + varName + "] 不存在；文件变量: " + vars.toString().trim());
                return result;
            }
            // 网格规模 = 各维度乘积（时间步 × y × x）
            long total = 1;
            List<String> dims = new ArrayList<>();
            for (ucar.nc2.Dimension d : var.getDimensions()) {
                dims.add(d.getName() + ":" + d.getLength());
                total *= d.getLength();
            }
            result.setGridCount(total);
            result.setStatus(true);
            result.setMessage("解析成功");
            result.getMeta().put("dimensions", dims);
            result.getMeta().put("dataType", String.valueOf(var.getDataType()));
            ucar.nc2.Attribute unitsAttr = nc.findGlobalAttribute(varName + ":units");
            if (unitsAttr == null) {
                unitsAttr = var.findAttribute("units");
            }
            result.getMeta().put("units", unitsAttr == null ? "" : String.valueOf(unitsAttr.getValue(0)));
            result.getMeta().put("fileSize", file.length());
            return result;
        } catch (Throwable e) {
            result.setStatus(false);
            result.setMessage("NetCDF 打开失败: " + e.getMessage());
            return result;
        } finally {
            if (nc != null) {
                try { nc.close(); } catch (Exception ignored) { }
            }
        }
    }

    private void log(ParseResult r) {
        try {
            jdbcTemplate.update(
                    "INSERT INTO ss_meteo_nc_log (file_name, grid_count, status, message, data_time) VALUES (?,?,?,?,?)",
                    r.getFileName(), r.getGridCount(), Boolean.TRUE.equals(r.getStatus()) ? 1 : 0,
                    r.getMessage(), r.getDataTime());
        } catch (Exception e) {
            log.error("写入NC解析日志失败: file={}", r.getFileName(), e);
        }
    }

    private static String str(Object o) {
        return o == null ? "" : String.valueOf(o);
    }

    private static int intVal(Object o, int def) {
        try {
            return o == null ? def : (Integer.parseInt(str(o)));
        } catch (Exception e) {
            return def;
        }
    }
}
