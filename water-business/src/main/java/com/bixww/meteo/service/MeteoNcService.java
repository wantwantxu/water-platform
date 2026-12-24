package com.bixww.meteo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bixww.meteo.mapper.MeteoNcLogMapper;
import com.bixww.meteo.mapper.MeteoNcRuleMapper;
import com.bixww.meteo.model.MeteoNcLog;
import com.bixww.meteo.model.MeteoNcRule;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ucar.nc2.Attribute;
import ucar.nc2.Dimension;
import ucar.nc2.NetcdfFile;
import ucar.nc2.Variable;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
public class MeteoNcService {

    private static final String DEFAULT_RULE_ID = "default";

    private final MeteoNcRuleMapper ruleMapper;
    private final MeteoNcLogMapper logMapper;

    public MeteoNcService(MeteoNcRuleMapper ruleMapper, MeteoNcLogMapper logMapper) {
        this.ruleMapper = ruleMapper;
        this.logMapper = logMapper;
    }

    public Map<String, Object> getRule() {
        MeteoNcRule rule = getRuleEntity();
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("enabled", rule.getEnabled());
        row.put("base_path", rule.getBasePath());
        row.put("sub_path", rule.getSubPath());
        row.put("file_regex", rule.getFileRegex());
        row.put("var_name", rule.getVarName());
        row.put("time_dim", rule.getTimeDim());
        row.put("crs", rule.getCrs());
        row.put("resample", rule.getResample());
        return row;
    }

    public int saveRule(Map<String, Object> rule) {
        MeteoNcRule entity = new MeteoNcRule();
        entity.setId(DEFAULT_RULE_ID);
        entity.setEnabled(intVal(rule.get("enabled"), 1));
        entity.setBasePath(str(rule.getOrDefault("basePath", "/data/meteo/")));
        entity.setSubPath(str(rule.getOrDefault("subPath", "grid_rainfall/cma/")));
        entity.setFileRegex(str(rule.getOrDefault("fileRegex", "^Z_NAFP_C_BABJ_(\\d{8})(\\d{6})_P_.*\\.nc$")));
        entity.setVarName(str(rule.getOrDefault("varName", "tp")));
        entity.setTimeDim(str(rule.getOrDefault("timeDim", "time")));
        entity.setCrs(str(rule.getOrDefault("crs", "4326")));
        entity.setResample(str(rule.getOrDefault("resample", "nearest")));
        if (ruleMapper.selectById(DEFAULT_RULE_ID) == null) {
            ruleMapper.insert(entity);
        } else {
            ruleMapper.updateById(entity);
        }
        return 1;
    }

    public ParseResult parseByPath(String path) {
        if (path == null || path.trim().isEmpty()) {
            throw new IllegalArgumentException("请提供文件路径");
        }
        try {
            Map<String, Object> rule = getRule();
            File root = new File(str(rule.get("base_path")) + str(rule.get("sub_path"))).getCanonicalFile();
            File file = new File(path.trim()).getCanonicalFile();
            if (!file.getPath().startsWith(root.getPath() + File.separator)
                    || !file.getName().toLowerCase(Locale.ROOT).endsWith(".nc") || !file.isFile()) {
                throw new IllegalArgumentException("文件不在解析目录内或不是有效的NC文件");
            }
            ParseResult result = parseFile(file, rule);
            log(result);
            return result;
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalArgumentException("文件路径校验失败: " + e.getMessage());
        }
    }

    public List<ParseResult> scan() {
        Map<String, Object> rule = getRule();
        String dir = str(rule.get("base_path")) + str(rule.get("sub_path"));
        File root = new File(dir);
        if (!root.isDirectory()) {
            throw new IllegalArgumentException("目录不存在: " + dir);
        }
        Pattern pattern;
        try {
            pattern = Pattern.compile(str(rule.get("file_regex")));
        } catch (Exception e) {
            throw new IllegalArgumentException("文件名正则非法: " + e.getMessage());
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
        return results;
    }

    public List<Map<String, Object>> logs() {
        List<MeteoNcLog> rows = logMapper.selectList(new LambdaQueryWrapper<MeteoNcLog>()
                .orderByDesc(MeteoNcLog::getDataTime)
                .last("LIMIT 100"));
        List<Map<String, Object>> out = new ArrayList<>(rows.size());
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        for (MeteoNcLog row : rows) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("file_name", row.getFileName());
            item.put("grid_count", row.getGridCount());
            item.put("status", row.getStatus());
            item.put("message", row.getMessage());
            String tm = row.getDataTime() == null ? null : row.getDataTime().format(fmt);
            item.put("data_time", tm);
            item.put("parse_time", tm);
            out.add(item);
        }
        return out;
    }

    private MeteoNcRule getRuleEntity() {
        MeteoNcRule rule = ruleMapper.selectById(DEFAULT_RULE_ID);
        if (rule == null) {
            Map<String, Object> defaults = new LinkedHashMap<>();
            saveRule(defaults);
            rule = ruleMapper.selectById(DEFAULT_RULE_ID);
        }
        return rule;
    }

    @Data
    public static class ParseResult {
        private String fileName;
        private Long gridCount;
        private Boolean status;
        private String message;
        private String dataTime;
        private Map<String, Object> meta = new LinkedHashMap<>();
    }

    private ParseResult parseFile(File file, Map<String, Object> rule) {
        ParseResult result = new ParseResult();
        result.setFileName(file.getName());
        NetcdfFile nc = null;
        try {
            nc = NetcdfFile.open(file.getAbsolutePath());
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
            Variable var = nc.findVariable(varName);
            if (var == null) {
                result.setStatus(false);
                StringBuilder vars = new StringBuilder();
                for (Variable v : nc.getVariables()) {
                    vars.append(v.getShortName()).append(" ");
                }
                result.setMessage("变量 [" + varName + "] 不存在；文件变量: " + vars.toString().trim());
                return result;
            }
            long total = 1;
            List<String> dims = new ArrayList<>();
            for (Dimension d : var.getDimensions()) {
                dims.add(d.getName() + ":" + d.getLength());
                total *= d.getLength();
            }
            result.setGridCount(total);
            result.setStatus(true);
            result.setMessage("解析成功");
            result.getMeta().put("dimensions", dims);
            result.getMeta().put("dataType", String.valueOf(var.getDataType()));
            Attribute unitsAttr = nc.findGlobalAttribute(varName + ":units");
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
                try {
                    nc.close();
                } catch (Exception ignored) {
                }
            }
        }
    }

    private void log(ParseResult r) {
        try {
            MeteoNcLog entity = new MeteoNcLog();
            entity.setFileName(r.getFileName());
            entity.setGridCount(r.getGridCount() == null ? null : String.valueOf(r.getGridCount()));
            entity.setStatus(Boolean.TRUE.equals(r.getStatus()) ? 1 : 0);
            entity.setMessage(r.getMessage());
            entity.setDataTime(parseDataTime(r.getDataTime()));
            logMapper.insert(entity);
        } catch (Exception e) {
            log.error("写入NC解析日志失败: file={}", r.getFileName(), e);
        }
    }

    private LocalDateTime parseDataTime(String dataTime) {
        if (dataTime != null) {
            try {
                String ts = dataTime.trim();
                if (ts.length() == 14) {
                    return LocalDateTime.parse(ts, DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
                }
                if (ts.length() == 8) {
                    return LocalDateTime.parse(ts + "000000", DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
                }
                if (ts.length() == 10) {
                    return LocalDateTime.parse(ts + "0000", DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
                }
            } catch (Exception ignored) {
            }
        }
        return LocalDateTime.now();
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
