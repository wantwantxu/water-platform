package com.bixww.auth.sys.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bixww.auth.core.service.OauthUser;
import com.bixww.auth.core.util.SecurityUtils;
import com.bixww.auth.sys.dto.SysMenuDto;
import com.bixww.auth.sys.dto.SysUserDto;
import com.bixww.auth.sys.mapper.SysPortalMapper;
import com.bixww.auth.sys.mapper.SysRoleMapper;
import com.bixww.auth.sys.mapper.SysSystemMapper;
import com.bixww.auth.sys.model.SysRole;
import com.bixww.auth.sys.model.SysRolesLayers;
import com.bixww.auth.sys.model.SysSystem;
import com.bixww.auth.sys.model.SysUsersRoles;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SysPortalService {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private final SysUserService sysUserService;
    private final SysUsersRolesService sysUsersRolesService;
    private final SysRolesLayersService sysRolesLayersService;
    private final SysRoleMapper sysRoleMapper;
    private final SysSystemMapper sysSystemMapper;
    private final SysPortalMapper sysPortalMapper;

    public Map<String, Object> init(String systemCode) {
        Map<String, Object> result = new LinkedHashMap<>();
        String menuSysId = null;

        // 1. 当前用户信息
        OauthUser loginUser = SecurityUtils.getUser();
        SysUserDto user = loginUser == null ? null : sysUserService.getByUsername(loginUser.getUsername());
        if (user != null) {
            Map<String, Object> userInfo = new LinkedHashMap<>();
            userInfo.put("id", user.getId());
            userInfo.put("username", user.getUsername());
            userInfo.put("name", user.getName());
            userInfo.put("dataScope", user.getDataScope());

            List<SysUsersRoles> userRoles = sysUsersRolesService.listByUserId(user.getId());
            if (userRoles != null && !userRoles.isEmpty()) {
                SysUsersRoles first = userRoles.get(0);
                userInfo.put("roleId", first.getRoleId());
                try {
                    SysRole role = sysRoleMapper.selectById(first.getRoleId());
                    if (role != null) {
                        userInfo.put("roleName", role.getName());
                        userInfo.put("dataScope", role.getDataScope() != null ? role.getDataScope() : "ALL");
                    }
                } catch (Exception ignored) {
                    userInfo.put("roleName", "");
                }
            }
            result.put("userInfo", userInfo);

            // 2. 菜单（按角色 + 指定系统过滤）
            if (systemCode != null && !systemCode.isEmpty()) {
                try {
                    List<SysSystem> systems = sysSystemMapper.selectList(
                            new LambdaQueryWrapper<SysSystem>().eq(SysSystem::getCode, systemCode).last("LIMIT 1"));
                    if (!systems.isEmpty()) {
                        menuSysId = systems.get(0).getId();
                    }
                } catch (Exception ignored) {
                    // 系统码未登记则不过滤（返回全部），保持向后兼容
                }
            }
            List<SysMenuDto> menus = sysUserService.listResource(user.getId(), menuSysId);
            result.put("menus", menus != null ? menus : Collections.emptyList());
            List<String> permissions = new ArrayList<>();
            if (menus != null) {
                for (SysMenuDto menu : menus) {
                    if (menu != null && menu.getPermission() != null && !menu.getPermission().trim().isEmpty()
                            && !permissions.contains(menu.getPermission())) {
                        permissions.add(menu.getPermission());
                    }
                }
            }
            result.put("permissions", permissions);

            // 3. 图层树（按角色过滤）
            String roleId = userRoles != null && !userRoles.isEmpty() ? userRoles.get(0).getRoleId() : null;
            String dataScope = (String) userInfo.get("dataScope");
            result.put("layerTree", buildLayerTree(roleId, dataScope));
        }

        // 4. 全部系统列表
        try {
            List<SysSystem> sysList = sysSystemMapper.selectList(
                    new LambdaQueryWrapper<SysSystem>().orderByAsc(SysSystem::getSort));
            List<Map<String, Object>> systems = new ArrayList<>(sysList.size());
            for (SysSystem sys : sysList) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("id", sys.getId());
                item.put("name", sys.getName());
                item.put("code", sys.getCode());
                systems.add(item);
            }
            result.put("systems", systems);
        } catch (Exception e) {
            result.put("systems", Collections.emptyList());
        }

        // 5. 门户参数配置（按 systemCode）
        if (systemCode != null && !systemCode.isEmpty()) {
            try {
                List<Map<String, Object>> configs = sysPortalMapper.selectPortalConfigs(systemCode);
                Map<String, String> portalConfig = new LinkedHashMap<>();
                for (Map<String, Object> row : configs) {
                    portalConfig.put(
                            String.valueOf(row.get("config_key")),
                            String.valueOf(row.get("config_value")));
                }
                result.put("portalConfig", portalConfig);

                try {
                    List<Map<String, Object>> baseLayers = sysPortalMapper.selectBaseLayers(menuSysId);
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
                                JsonNode cfg = OBJECT_MAPPER.readTree(bcfg);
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

        return result;
    }

    private List<Map<String, Object>> buildLayerTree(String roleId, String dataScope) {
        try {
            List<Map<String, Object>> allLayers = sysPortalMapper.selectMapLayers();
            if (allLayers.isEmpty()) {
                return Collections.emptyList();
            }

            Map<String, String> sysNames = new HashMap<>();
            try {
                for (SysSystem sys : sysSystemMapper.selectList(null)) {
                    sysNames.put(String.valueOf(sys.getId()), String.valueOf(sys.getName()));
                }
            } catch (Exception ignored) {
            }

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

            Map<String, List<Map<String, Object>>> grouped = new LinkedHashMap<>();
            for (Map<String, Object> layer : allLayers) {
                String layerId = String.valueOf(layer.get("id"));
                if (allowedIds != null && !allowedIds.contains(layerId)) {
                    continue;
                }
                String sysId = String.valueOf(layer.get("sys_id"));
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
                String cfgJson = layer.get("config_json") == null ? null : String.valueOf(layer.get("config_json"));
                if (cfgJson != null && !cfgJson.trim().isEmpty() && !"null".equals(cfgJson)) {
                    try {
                        JsonNode cfg = OBJECT_MAPPER.readTree(cfgJson);
                        if (cfg.isObject()) {
                            cfg.fields().forEachRemaining(e -> putTyped(node, e.getKey(), e.getValue()));
                        }
                    } catch (Exception ignored) {
                        // config_json 非法时不影响默认字段输出
                    }
                }
                grouped.computeIfAbsent(sysName, k -> new ArrayList<>()).add(node);
            }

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

    /** config_json 值按原始类型放入输出节点：数字/布尔保留类型，其余转字符串 */
    private static void putTyped(Map<String, Object> target, String key, JsonNode v) {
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
}
