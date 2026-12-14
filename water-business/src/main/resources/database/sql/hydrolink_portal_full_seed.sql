-- ============================================================================
-- hydrolink-portal 全量种子数据补全
-- ----------------------------------------------------------------------------
-- 目的：把 hydrolink-ui 前端代码里硬编码的「顶部菜单 / 图层(含底部图标菜单) /
--       底图」数据，落到后端门户表，使 GET /sysPortal/init 能一次返回完整配置，
--       前端不再依赖 mock 的 DEMO_MENUS / DEMO_LAYER_TREE / DEMO_BASE_LAYERS /
--       subIcon nameList。
--
-- 数据来源（hydrolink-ui）：
--   - 顶部菜单：src/mock/data/portal.js  DEMO_MENUS + header/index.vue icon map
--   - 图层/底部图标：src/mock/data/portal.js DEMO_LAYER_TREE
--                    + src/components/subIcon/model/index.vue nameList(35 项)
--   - 底图：src/mock/data/portal.js  DEMO_BASE_LAYERS(8 个图源)
--
-- 幂等：全部 ON CONFLICT，可重复执行。
-- 列为 PG 实际列名：ss_config_map_layer 用 layer_code/layer_name（无 sort 列）。
-- ============================================================================

-- ---------------------------------------------------------------------------
-- 1) 顶部菜单（补齐 /radar /forecast /analysis /cockpit；单站预报 icon 对齐前端）
-- ---------------------------------------------------------------------------
INSERT INTO ss_sys_menu (id, name, pid, icon, path, is_show, sort, type, component, permission, sys_id) VALUES
    ('hydrolink_home',     '首页',       '0', 'el-icon-s-home',        '/index',    1, 10, 4, 'pages/home/index.vue',     NULL, 'hydrolink'),
    ('hydrolink_rainfall', '雨情服务',   '0', 'el-icon-heavy-rain',    '/rainfall', 1, 20, 4, 'pages/rainfall/index.vue',  NULL, 'hydrolink'),
    ('hydrolink_water',    '水情服务',   '0', 'el-icon-s-data',        '/water',    1, 30, 4, 'pages/water/index.vue',     NULL, 'hydrolink'),
    ('hydrolink_radar',    '预警预报',   '0', 'el-icon-map-location',  '/radar',    1, 40, 4, 'pages/radar/index.vue',     NULL, 'hydrolink'),
    ('hydrolink_single',   '单站预报',   '0', 'el-icon-data-line',     '/single',   1, 50, 4, 'pages/single/index.vue',    NULL, 'hydrolink'),
    ('hydrolink_forecast', '综合服务',   '0', 'el-icon-s-flag',        '/forecast', 1, 60, 4, 'pages/forecast/index.vue',  NULL, 'hydrolink'),
    ('hydrolink_analysis', '统计分析',   '0', 'el-icon-data-analysis', '/analysis', 1, 70, 4, 'pages/analysis/index.vue',  NULL, 'hydrolink'),
    ('hydrolink_cockpit',  '综合驾驶舱', '0', 'el-icon-data-board',    '/cockpit',  1, 80, 4, 'pages/cockpit/index.vue',   NULL, 'hydrolink')
ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, pid = EXCLUDED.pid, icon = EXCLUDED.icon,
    path = EXCLUDED.path, is_show = EXCLUDED.is_show, sort = EXCLUDED.sort, type = EXCLUDED.type,
    component = EXCLUDED.component, permission = EXCLUDED.permission, sys_id = EXCLUDED.sys_id;

-- 顶部菜单角色关联：admin / operator / viewer 全部可见
DELETE FROM ss_sys_roles_menus
WHERE menu_id IN ('hydrolink_home','hydrolink_rainfall','hydrolink_water','hydrolink_radar',
                  'hydrolink_single','hydrolink_forecast','hydrolink_analysis','hydrolink_cockpit')
  AND role_id IN ('role_admin','role_operator','role_viewer');

INSERT INTO ss_sys_roles_menus (id, menu_id, role_id) VALUES
    ('rm_hydrolink_admin_home',     'hydrolink_home',     'role_admin'),
    ('rm_hydrolink_admin_rainfall', 'hydrolink_rainfall', 'role_admin'),
    ('rm_hydrolink_admin_water',    'hydrolink_water',    'role_admin'),
    ('rm_hydrolink_admin_radar',    'hydrolink_radar',    'role_admin'),
    ('rm_hydrolink_admin_single',   'hydrolink_single',   'role_admin'),
    ('rm_hydrolink_admin_forecast', 'hydrolink_forecast', 'role_admin'),
    ('rm_hydrolink_admin_analysis', 'hydrolink_analysis', 'role_admin'),
    ('rm_hydrolink_admin_cockpit',  'hydrolink_cockpit',  'role_admin'),
    ('rm_hydrolink_operator_home',     'hydrolink_home',     'role_operator'),
    ('rm_hydrolink_operator_rainfall', 'hydrolink_rainfall', 'role_operator'),
    ('rm_hydrolink_operator_water',    'hydrolink_water',    'role_operator'),
    ('rm_hydrolink_operator_radar',    'hydrolink_radar',    'role_operator'),
    ('rm_hydrolink_operator_single',   'hydrolink_single',   'role_operator'),
    ('rm_hydrolink_operator_forecast', 'hydrolink_forecast', 'role_operator'),
    ('rm_hydrolink_operator_analysis', 'hydrolink_analysis', 'role_operator'),
    ('rm_hydrolink_operator_cockpit',  'hydrolink_cockpit',  'role_operator'),
    ('rm_hydrolink_viewer_home',     'hydrolink_home',     'role_viewer'),
    ('rm_hydrolink_viewer_rainfall', 'hydrolink_rainfall', 'role_viewer'),
    ('rm_hydrolink_viewer_water',    'hydrolink_water',    'role_viewer'),
    ('rm_hydrolink_viewer_radar',    'hydrolink_radar',    'role_viewer'),
    ('rm_hydrolink_viewer_single',   'hydrolink_single',   'role_viewer'),
    ('rm_hydrolink_viewer_forecast', 'hydrolink_forecast', 'role_viewer'),
    ('rm_hydrolink_viewer_analysis', 'hydrolink_analysis', 'role_viewer'),
    ('rm_hydrolink_viewer_cockpit',  'hydrolink_cockpit',  'role_viewer')
ON CONFLICT (id) DO UPDATE SET menu_id = EXCLUDED.menu_id, role_id = EXCLUDED.role_id;

-- ---------------------------------------------------------------------------
-- 2) 图层（35 项，含底部图标菜单 nameList 全部图层）
--    分组：水雨情监测 / 降雨预报 / 水利对象
--    config_json 的 value 用数字，供 layerControl 与 subIcon 按 value 联动
-- ---------------------------------------------------------------------------
INSERT INTO ss_config_map_layer
    (id, layer_code, layer_name, layer_type, data_source_type, service_type, visible, refresh_interval, config_json, sys_id, group_name)
VALUES
    -- 水雨情监测
    (1001, 'hydrolink_layer_1001', '实时雨情',   'business', 'postgresql', 'rest', 0, 60, '{"value":1001}', 'hydrolink', '水雨情监测'),
    (1002, 'hydrolink_layer_1002', '实时水情',   'business', 'postgresql', 'rest', 0, 60, '{"value":1002}', 'hydrolink', '水雨情监测'),
    (1003, 'hydrolink_layer_1003', '天气实况',   'business', 'postgresql', 'rest', 0, 60, '{"value":1003}', 'hydrolink', '水雨情监测'),
    (1004, 'hydrolink_layer_1004', '卫星云图',   'business', 'postgresql', 'rest', 0, 60, '{"value":1004}', 'hydrolink', '水雨情监测'),
    (1005, 'hydrolink_layer_1005', '气象雷达',   'business', 'postgresql', 'rest', 0, 60, '{"value":1005}', 'hydrolink', '水雨情监测'),
    (1006, 'hydrolink_layer_1006', '雨量等值面', 'business', 'postgresql', 'rest', 0, 60, '{"value":1006}', 'hydrolink', '水雨情监测'),
    (1007, 'hydrolink_layer_1007', '水情预警',   'business', 'postgresql', 'rest', 0, 60, '{"value":1007}', 'hydrolink', '水雨情监测'),
    (8001, 'hydrolink_layer_8001', '视频监控',   'business', 'postgresql', 'rest', 0, 60, '{"value":8001}', 'hydrolink', '水雨情监测'),
    -- 降雨预报
    (2001, 'hydrolink_layer_2001', '气象预警',   'business', 'postgresql', 'rest', 0, 60, '{"value":2001}', 'hydrolink', '降雨预报'),
    (2002, 'hydrolink_layer_2002', '雷达测雨',   'business', 'postgresql', 'rest', 0, 60, '{"value":2002}', 'hydrolink', '降雨预报'),
    (2003, 'hydrolink_layer_2003', '24h降雨',    'business', 'postgresql', 'rest', 0, 60, '{"value":2003}', 'hydrolink', '降雨预报'),
    (2004, 'hydrolink_layer_2004', '48h降雨',    'business', 'postgresql', 'rest', 0, 60, '{"value":2004}', 'hydrolink', '降雨预报'),
    (2005, 'hydrolink_layer_2005', '72h降雨',    'business', 'postgresql', 'rest', 0, 60, '{"value":2005}', 'hydrolink', '降雨预报'),
    (2006, 'hydrolink_layer_2006', '降雨落区',   'business', 'postgresql', 'rest', 0, 60, '{"value":2006}', 'hydrolink', '降雨预报'),
    (2007, 'hydrolink_layer_2007', '风场',       'business', 'postgresql', 'rest', 0, 60, '{"value":2007}', 'hydrolink', '降雨预报'),
    (2008, 'hydrolink_layer_2008', '浪场',       'business', 'postgresql', 'rest', 0, 60, '{"value":2008}', 'hydrolink', '降雨预报'),
    (2009, 'hydrolink_layer_2009', '副高',       'business', 'postgresql', 'rest', 0, 60, '{"value":2009}', 'hydrolink', '降雨预报'),
    -- 水利对象
    (3001, 'hydrolink_layer_3001', '山洪灾害点', 'business', 'postgresql', 'rest', 0, 60, '{"value":3001}', 'hydrolink', '水利对象'),
    (3002, 'hydrolink_layer_3002', '内涝点',     'business', 'postgresql', 'rest', 0, 60, '{"value":3002}', 'hydrolink', '水利对象'),
    (3003, 'hydrolink_layer_3003', '水库',       'business', 'postgresql', 'rest', 0, 60, '{"value":3003}', 'hydrolink', '水利对象'),
    (3004, 'hydrolink_layer_3004', '水电站',     'business', 'postgresql', 'rest', 0, 60, '{"value":3004}', 'hydrolink', '水利对象'),
    (3005, 'hydrolink_layer_3005', '河心州岛',   'business', 'postgresql', 'rest', 0, 60, '{"value":3005}', 'hydrolink', '水利对象'),
    (3006, 'hydrolink_layer_3006', '船舶停靠点', 'business', 'postgresql', 'rest', 0, 60, '{"value":3006}', 'hydrolink', '水利对象'),
    (3007, 'hydrolink_layer_3007', '湿地公园',   'business', 'postgresql', 'rest', 0, 60, '{"value":3007}', 'hydrolink', '水利对象'),
    (3008, 'hydrolink_layer_3008', '医疗',       'business', 'postgresql', 'rest', 0, 60, '{"value":3008}', 'hydrolink', '水利对象'),
    (3009, 'hydrolink_layer_3009', '学校',       'business', 'postgresql', 'rest', 0, 60, '{"value":3009}', 'hydrolink', '水利对象'),
    (3010, 'hydrolink_layer_3010', '商超',       'business', 'postgresql', 'rest', 0, 60, '{"value":3010}', 'hydrolink', '水利对象'),
    (3011, 'hydrolink_layer_3011', '车站',       'business', 'postgresql', 'rest', 0, 60, '{"value":3011}', 'hydrolink', '水利对象'),
    (3012, 'hydrolink_layer_3012', '加油站',     'business', 'postgresql', 'rest', 0, 60, '{"value":3012}', 'hydrolink', '水利对象'),
    (3013, 'hydrolink_layer_3013', '银行',       'business', 'postgresql', 'rest', 0, 60, '{"value":3013}', 'hydrolink', '水利对象'),
    (3014, 'hydrolink_layer_3014', '餐馆',       'business', 'postgresql', 'rest', 0, 60, '{"value":3014}', 'hydrolink', '水利对象'),
    (3015, 'hydrolink_layer_3015', '住宿',       'business', 'postgresql', 'rest', 0, 60, '{"value":3015}', 'hydrolink', '水利对象'),
    (3016, 'hydrolink_layer_3016', '景点',       'business', 'postgresql', 'rest', 0, 60, '{"value":3016}', 'hydrolink', '水利对象'),
    (3017, 'hydrolink_layer_3017', '充电站',     'business', 'postgresql', 'rest', 0, 60, '{"value":3017}', 'hydrolink', '水利对象'),
    (3018, 'hydrolink_layer_3018', '港口码头',   'business', 'postgresql', 'rest', 0, 60, '{"value":3018}', 'hydrolink', '水利对象'),
    (3022, 'hydrolink_layer_3022', '采砂船',     'business', 'postgresql', 'rest', 0, 60, '{"value":3022}', 'hydrolink', '水利对象'),
    (3023, 'hydrolink_layer_3023', '山洪测站',   'business', 'postgresql', 'rest', 0, 60, '{"value":3023}', 'hydrolink', '水利对象'),
    (3024, 'hydrolink_layer_3024', '水文站',     'business', 'postgresql', 'rest', 0, 60, '{"value":3024}', 'hydrolink', '水利对象'),
    (4001, 'hydrolink_layer_4001', '人口普查',   'business', 'postgresql', 'rest', 0, 60, '{"value":4001}', 'hydrolink', '水利对象'),
    (7001, 'hydrolink_layer_7001', '洪水淹没',   'business', 'postgresql', 'rest', 0, 60, '{"value":7001}', 'hydrolink', '水利对象')
ON CONFLICT (id) DO UPDATE SET layer_code = EXCLUDED.layer_code, layer_name = EXCLUDED.layer_name,
    layer_type = EXCLUDED.layer_type, data_source_type = EXCLUDED.data_source_type,
    service_type = EXCLUDED.service_type, visible = EXCLUDED.visible,
    refresh_interval = EXCLUDED.refresh_interval, config_json = EXCLUDED.config_json,
    sys_id = EXCLUDED.sys_id, group_name = EXCLUDED.group_name;

SELECT setval(pg_get_serial_sequence('ss_config_map_layer', 'id'), GREATEST((SELECT MAX(id) FROM ss_config_map_layer), 1));

-- 图层角色关联：operator / viewer 关联全部图层（与 admin 的 ALL dataScope 等价可见）
DELETE FROM ss_sys_roles_layers WHERE role_id IN ('role_operator','role_viewer');
INSERT INTO ss_sys_roles_layers (id, role_id, layer_id)
SELECT 'rl_' || role_id || '_' || id, role_id, id
FROM ss_config_map_layer
CROSS JOIN (VALUES ('role_operator'), ('role_viewer')) AS r(role_id)
ON CONFLICT (id) DO UPDATE SET role_id = EXCLUDED.role_id, layer_id = EXCLUDED.layer_id;

-- ---------------------------------------------------------------------------
-- 3) 底图（8 个图源，来自 DEMO_BASE_LAYERS；id 用 2101~2108 避开原 2001/2002）
-- ---------------------------------------------------------------------------
INSERT INTO ss_config_map_base_layer (id, name, type, url, token, min_zoom, max_zoom, visible, sort, config_json, sys_id) VALUES
    (2101, '天地图影像',     'xyz', 'https://t{s}.tianditu.gov.cn/DataServer?T=img_w&X={x}&Y={y}&L={z}&tk={token}', 'f94c86b0a84c24ffa47431281930fc2d', 3, 18, 1, 10, '{"subdomains":"01234567","isOverlay":false}', 'hydrolink'),
    (2102, '天地图影像注记', 'xyz', 'https://t{s}.tianditu.gov.cn/DataServer?T=cia_w&X={x}&Y={y}&L={z}&tk={token}', 'f94c86b0a84c24ffa47431281930fc2d', 3, 18, 0, 20, '{"subdomains":"01234567","isOverlay":true}',  'hydrolink'),
    (2103, '天地图矢量',     'xyz', 'https://t{s}.tianditu.gov.cn/DataServer?T=vec_w&X={x}&Y={y}&L={z}&tk={token}', 'f94c86b0a84c24ffa47431281930fc2d', 3, 18, 0, 30, '{"subdomains":"01234567","isOverlay":false}', 'hydrolink'),
    (2104, '天地图矢量注记', 'xyz', 'https://t{s}.tianditu.gov.cn/DataServer?T=cva_w&X={x}&Y={y}&L={z}&tk={token}', 'f94c86b0a84c24ffa47431281930fc2d', 3, 18, 0, 40, '{"subdomains":"01234567","isOverlay":true}',  'hydrolink'),
    (2105, '高德地图',       'xyz', 'https://webrd0{s}.is.autonavi.com/appmaptile?lang=zh_cn&size=1&scale=1&style=8&x={x}&y={y}&z={z}', NULL, 3, 18, 0, 50, '{"subdomains":"1234","isOverlay":false}', 'hydrolink'),
    (2106, '高德影像',       'xyz', 'https://webst0{s}.is.autonavi.com/appmaptile?style=6&x={x}&y={y}&z={z}', NULL, 3, 18, 0, 60, '{"subdomains":"1234","isOverlay":false}', 'hydrolink'),
    (2107, '高德影像注记',   'xyz', 'https://webst0{s}.is.autonavi.com/appmaptile?style=8&x={x}&y={y}&z={z}', NULL, 3, 18, 0, 70, '{"subdomains":"1234","isOverlay":true}',  'hydrolink'),
    (2108, '智图深蓝',       'xyz', 'https://map.geoq.cn/ArcGIS/rest/services/ChinaOnlineStreetPurplishBlue/MapServer/tile/{z}/{y}/{x}', NULL, 3, 16, 0, 80, '{"isOverlay":false}', 'hydrolink')
ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, url = EXCLUDED.url,
    token = EXCLUDED.token, min_zoom = EXCLUDED.min_zoom, max_zoom = EXCLUDED.max_zoom,
    visible = EXCLUDED.visible, sort = EXCLUDED.sort, config_json = EXCLUDED.config_json,
    sys_id = EXCLUDED.sys_id;

SELECT setval(pg_get_serial_sequence('ss_config_map_base_layer', 'id'), GREATEST((SELECT MAX(id) FROM ss_config_map_base_layer), 1));
