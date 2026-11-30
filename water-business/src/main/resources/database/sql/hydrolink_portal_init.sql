CREATE TABLE IF NOT EXISTS ss_config_map_layer (
    id BIGSERIAL PRIMARY KEY,
    layer_code VARCHAR(100),
    layer_name VARCHAR(200),
    layer_type VARCHAR(50),
    data_source_type VARCHAR(50),
    request_url VARCHAR(1000),
    service_type VARCHAR(50),
    icon VARCHAR(200),
    visible INTEGER DEFAULT 0,
    refresh_interval INTEGER,
    style_json TEXT,
    config_json TEXT,
    sys_id VARCHAR(64),
    group_name VARCHAR(100),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS ss_config_map_base_layer (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(200),
    type VARCHAR(50),
    url VARCHAR(1000),
    token VARCHAR(500),
    min_zoom INTEGER DEFAULT 1,
    max_zoom INTEGER DEFAULT 18,
    visible INTEGER DEFAULT 1,
    sort INTEGER DEFAULT 0,
    config_json TEXT,
    sys_id VARCHAR(64),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS ss_sys_roles_layers (
    id VARCHAR(64) PRIMARY KEY,
    role_id VARCHAR(64) NOT NULL,
    layer_id BIGINT NOT NULL,
    UNIQUE (role_id, layer_id)
);

CREATE TABLE IF NOT EXISTS ss_sys_roles_systems (
    id VARCHAR(64) PRIMARY KEY,
    role_id VARCHAR(64) NOT NULL,
    system_id VARCHAR(64) NOT NULL,
    UNIQUE (role_id, system_id)
);

ALTER TABLE st_stbprp_b ADD COLUMN IF NOT EXISTS phcd VARCHAR(100);
ALTER TABLE st_stbprp_b ADD COLUMN IF NOT EXISTS comments VARCHAR(1000);
ALTER TABLE st_stbprp_b ADD COLUMN IF NOT EXISTS hnnm VARCHAR(200);
ALTER TABLE st_stbprp_b ADD COLUMN IF NOT EXISTS stlc VARCHAR(500);

CREATE TABLE IF NOT EXISTS st_pptn_r (
    stcd VARCHAR(32) NOT NULL,
    tm TIMESTAMP NOT NULL,
    drp NUMERIC(18, 4),
    intv NUMERIC(18, 4),
    pdr NUMERIC(18, 4),
    dyp NUMERIC(18, 4),
    wth VARCHAR(32),
    PRIMARY KEY (stcd, tm)
);

CREATE TABLE IF NOT EXISTS st_rsvr_r (
    stcd VARCHAR(32) NOT NULL,
    tm TIMESTAMP NOT NULL,
    rz NUMERIC(18, 4),
    inq NUMERIC(18, 4),
    w NUMERIC(18, 4),
    blrz NUMERIC(18, 4),
    otq NUMERIC(18, 4),
    rwchrcd VARCHAR(32),
    rwptn VARCHAR(32),
    inqdr NUMERIC(18, 4),
    msqmt VARCHAR(32),
    PRIMARY KEY (stcd, tm)
);

CREATE TABLE IF NOT EXISTS st_rvfcch_b (
    stcd VARCHAR(32) PRIMARY KEY,
    wrz NUMERIC(18, 4),
    grz NUMERIC(18, 4),
    grq NUMERIC(18, 4)
);

CREATE TABLE IF NOT EXISTS st_rsvrfsr_b (
    stcd VARCHAR(32) PRIMARY KEY,
    fsltdz NUMERIC(18, 4),
    fsltdw NUMERIC(18, 4)
);

CREATE TABLE IF NOT EXISTS st_rsvrfcch_b (
    stcd VARCHAR(32) PRIMARY KEY,
    rsvrtp VARCHAR(32),
    normz NUMERIC(18, 4),
    ckflz NUMERIC(18, 4),
    dsflz NUMERIC(18, 4),
    fldcp NUMERIC(18, 4)
);

INSERT INTO ss_sys_system (id, name, code, icon, description, sort, status)
VALUES ('hydrolink', '水文综合服务平台', 'hydrolink', 'el-icon-map-location', 'hydrolink-ui 门户系统', 2, 1)
ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, code = EXCLUDED.code, status = EXCLUDED.status;

INSERT INTO ss_sys_menu (id, name, pid, icon, path, is_show, sort, type, component, permission, sys_id) VALUES
    ('hydrolink_home', '首页', '0', 'el-icon-s-home', '/index', 1, 10, 4, 'pages/home/index.vue', NULL, 'hydrolink'),
    ('hydrolink_rainfall', '雨情服务', '0', 'el-icon-heavy-rain', '/rainfall', 1, 20, 4, 'pages/rainfall/index.vue', NULL, 'hydrolink'),
    ('hydrolink_water', '水情服务', '0', 'el-icon-s-data', '/water', 1, 30, 4, 'pages/water/index.vue', NULL, 'hydrolink'),
    ('hydrolink_single', '单站预报', '0', 'el-icon-data-analysis', '/single', 1, 50, 4, 'pages/single/index.vue', NULL, 'hydrolink')
ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, pid = EXCLUDED.pid, icon = EXCLUDED.icon,
    path = EXCLUDED.path, is_show = EXCLUDED.is_show, sort = EXCLUDED.sort, type = EXCLUDED.type,
    component = EXCLUDED.component, permission = EXCLUDED.permission, sys_id = EXCLUDED.sys_id;

DELETE FROM ss_sys_roles_menus
WHERE menu_id IN ('hydrolink_home', 'hydrolink_rainfall', 'hydrolink_water', 'hydrolink_single')
  AND role_id IN ('role_admin', 'role_operator', 'role_viewer');

INSERT INTO ss_sys_roles_menus (id, menu_id, role_id) VALUES
    ('rm_hydrolink_admin_home', 'hydrolink_home', 'role_admin'),
    ('rm_hydrolink_admin_rainfall', 'hydrolink_rainfall', 'role_admin'),
    ('rm_hydrolink_admin_water', 'hydrolink_water', 'role_admin'),
    ('rm_hydrolink_admin_single', 'hydrolink_single', 'role_admin'),
    ('rm_hydrolink_operator_home', 'hydrolink_home', 'role_operator'),
    ('rm_hydrolink_operator_rainfall', 'hydrolink_rainfall', 'role_operator'),
    ('rm_hydrolink_operator_water', 'hydrolink_water', 'role_operator'),
    ('rm_hydrolink_operator_single', 'hydrolink_single', 'role_operator'),
    ('rm_hydrolink_viewer_home', 'hydrolink_home', 'role_viewer'),
    ('rm_hydrolink_viewer_rainfall', 'hydrolink_rainfall', 'role_viewer'),
    ('rm_hydrolink_viewer_single', 'hydrolink_single', 'role_viewer')
ON CONFLICT (id) DO UPDATE SET menu_id = EXCLUDED.menu_id, role_id = EXCLUDED.role_id;

INSERT INTO ss_sys_roles_systems (id, role_id, system_id) VALUES
    ('rs_hydrolink_admin', 'role_admin', 'hydrolink'),
    ('rs_hydrolink_operator', 'role_operator', 'hydrolink'),
    ('rs_hydrolink_viewer', 'role_viewer', 'hydrolink')
ON CONFLICT DO NOTHING;

INSERT INTO ss_config_map_layer
    (id, layer_code, layer_name, layer_type, data_source_type, service_type, visible, refresh_interval, config_json, sys_id, group_name)
VALUES
    (1001, 'hydrolink_rain', '实时雨情', 'business', 'postgresql', 'rest', 0, 60, '{"value":1001}', 'hydrolink', '水雨情监测'),
    (1002, 'hydrolink_water', '实时水情', 'business', 'postgresql', 'rest', 0, 60, '{"value":1002}', 'hydrolink', '水雨情监测')
ON CONFLICT (id) DO UPDATE SET layer_code = EXCLUDED.layer_code, layer_name = EXCLUDED.layer_name,
    layer_type = EXCLUDED.layer_type, data_source_type = EXCLUDED.data_source_type, service_type = EXCLUDED.service_type,
    visible = EXCLUDED.visible, refresh_interval = EXCLUDED.refresh_interval, config_json = EXCLUDED.config_json,
    sys_id = EXCLUDED.sys_id, group_name = EXCLUDED.group_name;

SELECT setval(pg_get_serial_sequence('ss_config_map_layer', 'id'), GREATEST((SELECT MAX(id) FROM ss_config_map_layer), 1));

DELETE FROM ss_sys_roles_layers
WHERE id IN ('rl_operator_rain', 'rl_operator_water', 'rl_viewer_rain');

INSERT INTO ss_sys_roles_layers (id, role_id, layer_id) VALUES
    ('rl_operator_rain', 'role_operator', 1001),
    ('rl_operator_water', 'role_operator', 1002),
    ('rl_viewer_rain', 'role_viewer', 1001)
ON CONFLICT DO NOTHING;

INSERT INTO ss_config_map_base_layer (id, name, type, url, min_zoom, max_zoom, visible, sort, config_json, sys_id) VALUES
    (2001, 'OpenStreetMap', 'xyz', 'https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', 1, 19, 1, 10, '{"subdomains":"abc"}', 'hydrolink'),
    (2002, 'GeoQ 深蓝', 'xyz', 'https://map.geoq.cn/ArcGIS/rest/services/ChinaOnlineStreetPurplishBlue/MapServer/tile/{z}/{y}/{x}', 1, 16, 0, 20, '{"subdomains":"01234567"}', 'hydrolink')
ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, type = EXCLUDED.type, url = EXCLUDED.url,
    min_zoom = EXCLUDED.min_zoom, max_zoom = EXCLUDED.max_zoom, visible = EXCLUDED.visible,
    sort = EXCLUDED.sort, config_json = EXCLUDED.config_json, sys_id = EXCLUDED.sys_id;

SELECT setval(pg_get_serial_sequence('ss_config_map_base_layer', 'id'), GREATEST((SELECT MAX(id) FROM ss_config_map_base_layer), 1));

INSERT INTO st_stbprp_b (stcd, stnm, sttp, bsnm, addvcd, rvnm, lgtd, lttd, phcd, comments) VALUES
    ('A', '演示 A 站', 'RR', '演示流域', '420100', '演示河', 114.30, 30.55, 'MFA', 'ABAC A 区河道站'),
    ('B', '演示 B 站', 'RR', '演示流域', '420200', '演示河', 114.40, 30.60, 'MFB', 'ABAC B 区河道站'),
    ('C', '演示雨量站', 'PP', '演示流域', '420200', '演示河', 104.90, 31.20, 'MFYL', 'ABAC B 区雨量站'),
    ('D', '演示水库站', 'RR', '演示流域', '420200', '演示水库', 105.10, 31.40, 'MFSK', 'ABAC B 区水库站')
ON CONFLICT (stcd) DO UPDATE SET stnm = EXCLUDED.stnm, sttp = EXCLUDED.sttp, bsnm = EXCLUDED.bsnm,
    addvcd = EXCLUDED.addvcd, rvnm = EXCLUDED.rvnm, lgtd = EXCLUDED.lgtd, lttd = EXCLUDED.lttd,
    phcd = EXCLUDED.phcd, comments = EXCLUDED.comments;

INSERT INTO st_pptn_r (stcd, tm, drp, intv, pdr, dyp, wth)
SELECT stcd, tm, drp, intv, pdr, dyp, wth
FROM (VALUES
    ('A', DATE_TRUNC('hour', NOW()) - INTERVAL '2 hours', 2.5, 1, 1, 8.0, '7'),
    ('A', DATE_TRUNC('hour', NOW()) - INTERVAL '1 hour', 5.5, 1, 1, 8.0, '7'),
    ('C', DATE_TRUNC('hour', NOW()) - INTERVAL '2 hours', 12.0, 1, 1, 22.0, '7'),
    ('C', DATE_TRUNC('hour', NOW()) - INTERVAL '1 hour', 18.0, 1, 1, 22.0, '7')
) AS seed(stcd, tm, drp, intv, pdr, dyp, wth)
WHERE NOT EXISTS (SELECT 1 FROM st_pptn_r)
ON CONFLICT (stcd, tm) DO UPDATE SET drp = EXCLUDED.drp, intv = EXCLUDED.intv,
    pdr = EXCLUDED.pdr, dyp = EXCLUDED.dyp, wth = EXCLUDED.wth;

INSERT INTO st_river_r (stcd, tm, z, q, wptn, msqmt)
SELECT stcd, tm, z, q, wptn, msqmt
FROM (VALUES
    ('A', DATE_TRUNC('hour', NOW()) - INTERVAL '1 hour', 100.20, 12.5, '4', '1'),
    ('B', DATE_TRUNC('hour', NOW()) - INTERVAL '1 hour', 101.80, 22.0, '5', '1')
) AS seed(stcd, tm, z, q, wptn, msqmt)
WHERE NOT EXISTS (SELECT 1 FROM st_river_r)
ON CONFLICT (stcd, tm) DO UPDATE SET z = EXCLUDED.z, q = EXCLUDED.q,
    wptn = EXCLUDED.wptn, msqmt = EXCLUDED.msqmt;

INSERT INTO st_rsvr_r (stcd, tm, rz, inq, w, blrz, otq, rwptn, inqdr, msqmt)
SELECT stcd, tm, rz, inq, w, blrz, otq, rwptn, inqdr, msqmt
FROM (VALUES
    ('D', DATE_TRUNC('hour', NOW()) - INTERVAL '1 hour', 312.50, 35.0, 1250.0, 298.0, 8.0, '4', 1, '1')
) AS seed(stcd, tm, rz, inq, w, blrz, otq, rwptn, inqdr, msqmt)
WHERE NOT EXISTS (SELECT 1 FROM st_rsvr_r)
ON CONFLICT (stcd, tm) DO UPDATE SET rz = EXCLUDED.rz, inq = EXCLUDED.inq, w = EXCLUDED.w,
    blrz = EXCLUDED.blrz, otq = EXCLUDED.otq, rwptn = EXCLUDED.rwptn,
    inqdr = EXCLUDED.inqdr, msqmt = EXCLUDED.msqmt;

INSERT INTO st_rvfcch_b (stcd, wrz, grz, grq) VALUES
    ('A', 100.00, 100.50, 50.0),
    ('B', 101.00, 102.00, 60.0)
ON CONFLICT (stcd) DO UPDATE SET wrz = EXCLUDED.wrz, grz = EXCLUDED.grz, grq = EXCLUDED.grq;

INSERT INTO st_rsvrfsr_b (stcd, fsltdz, fsltdw) VALUES
    ('D', 310.00, 1200.0)
ON CONFLICT (stcd) DO UPDATE SET fsltdz = EXCLUDED.fsltdz, fsltdw = EXCLUDED.fsltdw;

INSERT INTO st_rsvrfcch_b (stcd, rsvrtp, normz, ckflz, dsflz, fldcp) VALUES
    ('D', '1', 300.00, 315.00, 295.00, 1400.0)
ON CONFLICT (stcd) DO UPDATE SET rsvrtp = EXCLUDED.rsvrtp, normz = EXCLUDED.normz,
    ckflz = EXCLUDED.ckflz, dsflz = EXCLUDED.dsflz, fldcp = EXCLUDED.fldcp;
