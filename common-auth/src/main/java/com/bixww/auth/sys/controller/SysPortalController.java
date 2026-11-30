package com.bixww.auth.sys.controller;

import com.bixww.auth.sys.dto.SysMenuDto;
import com.bixww.auth.sys.dto.SysUserDto;
import com.bixww.auth.sys.model.SysRolesLayers;
import com.bixww.auth.sys.model.SysRolesSystems;
import com.bixww.auth.sys.model.SysSystem;
import com.bixww.auth.sys.model.SysUsersRoles;
import com.bixww.auth.sys.service.SysRolesLayersService;
import com.bixww.auth.sys.service.SysRolesSystemsService;
import com.bixww.auth.sys.service.SysUserService;
import com.bixww.auth.sys.service.SysUsersRolesService;
import com.bixww.auth.core.util.SecurityUtils;
import com.bixww.common.vo.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 门户初始化聚合接口。
 * <p>
 * 前端（如 hydrolink-ui）登录后只需调一次此接口，即可拿到全部权限数据：
 * 用户信息（含角色）、菜单（按角色过滤）、图层目录（按角色过滤）、系统列表。
 * 替代原来前端分别调 6+ 个接口拼装的方案。
 * </p>
 */
@Slf4j
@RestController
@RequestMapping("/sysPortal")
@Api(tags = "门户初始化")
@RequiredArgsConstructor
public class SysPortalController {

    private final SysUserService sysUserService;
    private final SysUsersRolesService sysUsersRolesService;
    private final SysRolesSystemsService sysRolesSystemsService;
    private final SysRolesLayersService sysRolesLayersService;
    private final JdbcTemplate jdbcTemplate;

    /**
     * GET /sysPortal/init?systemCode=hydrolink
     * <p>
     * 返回当前登录用户的全部门户数据，一次调用拿到：
     * <ul>
     *   <li>userInfo — 用户信息（含 roleId / roleName / dataScope）</li>
     *   <li>menus — 菜单列表（后端已按角色过滤）</li>
     *   <li>layerTree — 图层树（已按角色过滤，按系统分组）</li>
     *   <li>systems — 全部系统列表</li>
     * </ul>
     * </p>
     */
    @ApiOperation("门户初始化（聚合用户/菜单/图层/系统数据）")
    @GetMapping("/init")
    public CommonResult<Map<String, Object>> init(
            @RequestParam(value = "systemCode", required = false) String systemCode) {

        Map<String, Object> result = new LinkedHashMap<>();
        // systemCode 对应的系统 id：菜单/图层/底图共用
        String menuSysId = null;

        // 1. 当前用户信息
        String username = SecurityUtils.getUser().getUsername();
        SysUserDto user = sysUserService.getByUsername(username);
        if (user != null) {
            Map<String, Object> userInfo = new LinkedHashMap<>();
            userInfo.put("id", user.getId());
            userInfo.put("username", user.getUsername());
            userInfo.put("name", user.getName());
            userInfo.put("dataScope", user.getDataScope());

            // 查角色
            List<SysUsersRoles> userRoles = sysUsersRolesService.listByUserId(user.getId());
            if (userRoles != null && !userRoles.isEmpty()) {
                SysUsersRoles first = userRoles.get(0);
                userInfo.put("roleId", first.getRoleId());
                // roleName 从 ss_sys_role 查
                try {
                    Map<String, Object> role = jdbcTemplate.queryForMap(
                            "SELECT name, data_scope FROM ss_sys_role WHERE id = ?", first.getRoleId());
                    userInfo.put("roleName", role.get("name"));
                    userInfo.put("dataScope", role.getOrDefault("data_scope", "ALL"));
                } catch (Exception ignored) {
                    userInfo.put("roleName", "");
                }
            }
            result.put("userInfo", userInfo);

            // 2. 菜单（按角色 + 指定系统过滤：systemCode 解析为系统 id，
            //    各门户只拿到挂在自己系统下的菜单，不混入其他系统的菜单）
            if (systemCode != null && !systemCode.isEmpty()) {
                try {
                    Map<String, Object> sys = jdbcTemplate.queryForMap(
                            "SELECT id FROM ss_sys_system WHERE code = ?", systemCode);
                    menuSysId = String.valueOf(sys.get("id"));
                } catch (Exception ignored) {
                    // 系统码未登记则不过滤（返回全部），保持向后兼容
                }
            }
            List<SysMenuDto> menus = sysUserService.listResource(user.getId(), menuSysId);
            result.put("menus", menus != null ? menus : Collections.emptyList());

            // 3. 图层树（按角色过滤）
            String roleId = userRoles != null && !userRoles.isEmpty() ? userRoles.get(0).getRoleId() : null;
            String dataScope = (String) userInfo.get("dataScope");
            result.put("layerTree", buildLayerTree(roleId, dataScope));
        }

        // 4. 全部系统列表
        try {
            List<Map<String, Object>> systems = jdbcTemplate.queryForList(
                    "SELECT id, name, code FROM ss_sys_system ORDER BY sort");
            result.put("systems", systems);
        } catch (Exception e) {
            result.put("systems", Collections.emptyList());
        }

        // 5. 门户参数配置（按 systemCode）
        if (systemCode != null && !systemCode.isEmpty()) {
            try {
                List<Map<String, Object>> configs = jdbcTemplate.queryForList(
                        "SELECT config_key, config_value FROM sys_portal_config WHERE system_code = ?",
                        systemCode);
                Map<String, String> portalConfig = new LinkedHashMap<>();
                for (Map<String, Object> row : configs) {
                    portalConfig.put(
                            String.valueOf(row.get("config_key")),
                            String.valueOf(row.get("config_value")));
                }
                result.put("portalConfig", portalConfig);

                // 底图（图源）配置：统一在 datahub-ui「底图配置」维护，按系统关联输出
                try {
                    List<Map<String, Object>> baseLayers = jdbcTemplate.queryForList(
                            "SELECT id, name, type, url, token, min_zoom, max_zoom, visible, sort, config_json"
                                    + " FROM ss_config_map_base_layer WHERE sys_id = ? ORDER BY sort, id",
                            menuSysId);
                    List<Map<String, Object>> baseOut = new ArrayList<>();
                    for (Map<String, Object> row : baseLayers) {
                        Map<String, Object> b = new LinkedHashMap<>();
                        b.put("id", row.get("id"));
                        b.put("name", row.get("name"));
                        b.put("type", row.get("type"));
                        b.put("url", row.get("url"));
                        b.put("token", row.get("token"));
                        b.put("minZoom", row.get("min_zoom"));
                        b.put("maxZoom", row.get("max_zoom"));
                        b.put("visible", row.get("visible"));
                        b.put("sort", row.get("sort"));
                        String bcfg = row.get("config_json") == null ? null : String.valueOf(row.get("config_json"));
                        if (bcfg != null && !bcfg.trim().isEmpty() && !"null".equals(bcfg)) {
                            try {
                                com.fasterxml.jackson.databind.JsonNode cfg = OBJECT_MAPPER.readTree(bcfg);
                                if (cfg.isObject()) {
                                    cfg.fields().forEachRemaining(e -> putTyped(b, e.getKey(), e.getValue()));
                                }
                            } catch (Exception ignored) {
                            }
                        }
                        baseOut.add(b);
                    }
                    result.put("baseLayers", baseOut);
                } catch (Exception e) {
                    log.warn("底图配置查询失败 systemCode={}: {}", systemCode, e.getMessage());
                    result.put("baseLayers", Collections.emptyList());
                }
            } catch (Exception e) {
                log.warn("门户参数查询失败 systemCode={}: {}", systemCode, e.getMessage());
                result.put("portalConfig", Collections.emptyMap());
            }
        }

        return CommonResult.success(result);
    }

    /**
     * 构建按角色过滤的图层树。
     * - dataScope=ALL：返回全部图层
     * - 其它：只返回 ss_sys_roles_layers 中该角色关联的图层
     */
    private static final com.fasterxml.jackson.databind.ObjectMapper OBJECT_MAPPER =
            new com.fasterxml.jackson.databind.ObjectMapper();

    /** config_json 值按原始类型放入输出节点：数字/布尔保留类型（前端 value 需要数字匹配），其余转字符串 */
    private static void putTyped(Map<String, Object> target, String key, com.fasterxml.jackson.databind.JsonNode v) {
        if (v == null || v.isNull()) {
            return;
        }
        if (v.isNumber()) {
            if (v.canConvertToLong()) {
                target.put(key, v.asLong());
            } else {
                target.put(key, v.asDouble());
            }
        } else if (v.isBoolean()) {
            target.put(key, v.asBoolean());
        } else if (v.isValueNode()) {
            target.put(key, v.asText());
        } else if (v.isArray()) {
            // 数组保留 List（如底图 subdomains），leaflet 等前端需要可迭代结构
            List<Object> list = new ArrayList<>();
            v.forEach(item -> {
                if (item.isNumber() && item.canConvertToLong()) {
                    list.add(item.asLong());
                } else if (item.isBoolean()) {
                    list.add(item.asBoolean());
                } else if (item.isValueNode()) {
                    list.add(item.asText());
                } else {
                    list.add(item.toString());
                }
            });
            target.put(key, list);
        } else {
            target.put(key, OBJECT_MAPPER.convertValue(v, Map.class));
        }
    }

    private List<Map<String, Object>> buildLayerTree(String roleId, String dataScope) {
        try {
            // 全量图层定义（PG 实际列为 layer_code/layer_name，无 sort，按 id 排序；
            // config_json 为各前端系统独有属性（如 hydrolink 的数字 value、角色等），输出时合并进节点）
            List<Map<String, Object>> allLayers = jdbcTemplate.queryForList(
                    "SELECT id, layer_name AS name, layer_code AS code, visible, sys_id, config_json, group_name FROM ss_config_map_layer ORDER BY id");
            if (allLayers.isEmpty()) {
                return Collections.emptyList();
            }

            // 全部系统（用于分组）
            Map<String, String> sysNames = new HashMap<>();
            try {
                for (Map<String, Object> sys : jdbcTemplate.queryForList(
                        "SELECT id, name FROM ss_sys_system")) {
                    sysNames.put(String.valueOf(sys.get("id")), String.valueOf(sys.get("name")));
                }
            } catch (Exception ignored) {}

            // 角色允许的图层 ID 集合
            Set<String> allowedIds = null; // null = 全部可见
            if (!"ALL".equalsIgnoreCase(dataScope) && roleId != null) {
                List<SysRolesLayers> roleLayers = sysRolesLayersService.list(roleId);
                if (roleLayers != null && !roleLayers.isEmpty()) {
                    allowedIds = roleLayers.stream()
                            .map(l -> String.valueOf(l.getLayerId()))
                            .collect(Collectors.toSet());
                } else {
                    allowedIds = Collections.emptySet();
                }
            }

            // 按系统分组 + 权限过滤
            // 子项输出 label/value/checked：hydrolink-ui 图层面板按 item.label 渲染名称、
            // 按 item.value 做勾选联动（见 layerControl/control.vue），用 name/id 会渲染成空文本
            Map<String, List<Map<String, Object>>> grouped = new LinkedHashMap<>();
            for (Map<String, Object> layer : allLayers) {
                String layerId = String.valueOf(layer.get("id"));
                // 权限过滤
                if (allowedIds != null && !allowedIds.contains(layerId)) {
                    continue;
                }
                String sysId = String.valueOf(layer.get("sys_id"));
                // 分组名：group_name（业务分组，如"水雨情监测/水利对象"）优先；未填时回退系统名分组
                String groupName = layer.get("group_name") == null ? "" : String.valueOf(layer.get("group_name")).trim();
                String sysName = groupName.isEmpty() ? sysNames.getOrDefault(sysId, "未分组") : groupName;
                Map<String, Object> node = new LinkedHashMap<>();
                node.put("label", layer.get("name"));
                node.put("value", layerId);
                node.put("checked", "1".equals(String.valueOf(layer.get("visible"))));
                node.put("id", layer.get("id"));
                node.put("name", layer.get("name"));
                node.put("code", layer.get("code"));
                node.put("sysId", layer.get("sys_id"));
                if (!groupName.isEmpty()) {
                    node.put("group", groupName);
                }
                // 合并 config_json 自定义属性：不同前端系统可在此存放各自需要的格式字段
                // （例如 hydrolink 需要数字 value 做图层勾选联动），此处键值直接覆盖默认输出
                String cfgJson = layer.get("config_json") == null ? null : String.valueOf(layer.get("config_json"));
                if (cfgJson != null && !cfgJson.trim().isEmpty() && !"null".equals(cfgJson)) {
                    try {
                        com.fasterxml.jackson.databind.JsonNode cfg = OBJECT_MAPPER.readTree(cfgJson);
                        if (cfg.isObject()) {
                            cfg.fields().forEachRemaining(e -> putTyped(node, e.getKey(), e.getValue()));
                        }
                    } catch (Exception ignored) {
                        // config_json 非法时不影响默认字段输出
                    }
                }
                grouped.computeIfAbsent(sysName, k -> new ArrayList<>()).add(node);
            }

            // 转为树结构
            List<Map<String, Object>> tree = new ArrayList<>();
            for (Map.Entry<String, List<Map<String, Object>>> entry : grouped.entrySet()) {
                Map<String, Object> group = new LinkedHashMap<>();
                group.put("label", entry.getKey());
                group.put("children", entry.getValue());
                tree.add(group);
            }
            return tree;
        } catch (Exception e) {
            log.warn("构建图层树失败: {}", e.getMessage());
            return Collections.emptyList();
        }
    }
}
