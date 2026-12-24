-- ============================================================================
-- hydrolink 前后端联调：通用图层、预报模拟、值班驾驶舱、权限与测试数据
-- 幂等，可重复执行。新表遵循 ss_ 前缀、snake_case、create_time/update_time。
-- ============================================================================

SET TIME ZONE 'Asia/Shanghai';

CREATE TABLE IF NOT EXISTS ss_map_feature (
    id VARCHAR(64) PRIMARY KEY,
    layer_code INTEGER NOT NULL,
    feature_type VARCHAR(50),
    name VARCHAR(200) NOT NULL,
    subtype VARCHAR(100),
    addvcd VARCHAR(64),
    addvnm VARCHAR(255),
    lgtd NUMERIC(18,6),
    lttd NUMERIC(18,6),
    address VARCHAR(500),
    contact_user VARCHAR(100),
    contact_number VARCHAR(50),
    population BIGINT,
    density NUMERIC(18,4),
    children BIGINT,
    elderly BIGINT,
    area NUMERIC(18,4),
    extra_json TEXT,
    status INTEGER DEFAULT 1,
    remark VARCHAR(500),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_ss_map_feature_layer ON ss_map_feature(layer_code);
CREATE INDEX IF NOT EXISTS idx_ss_map_feature_addvcd ON ss_map_feature(addvcd);
CREATE INDEX IF NOT EXISTS idx_ss_map_feature_name ON ss_map_feature(name);
COMMENT ON TABLE ss_map_feature IS '一张图通用图层要素（医疗/学校/公园/人口普查等）';

CREATE TABLE IF NOT EXISTS ss_dangerarea_info (
    addvcd VARCHAR(64),
    addvnm VARCHAR(255),
    converge_intv VARCHAR(255),
    ditch_name VARCHAR(255),
    immediately_transfer VARCHAR(255),
    lgtd VARCHAR(255),
    lttd VARCHAR(255),
    name VARCHAR(255),
    prepare_transfer VARCHAR(255),
    risk_level VARCHAR(255),
    stcd VARCHAR(64),
    village VARCHAR(255),
    PRIMARY KEY (stcd)
);
ALTER TABLE ss_dangerarea_info ADD COLUMN IF NOT EXISTS id VARCHAR(64);

CREATE TABLE IF NOT EXISTS ss_hexinzhouisland_info (
    address VARCHAR(255),
    addvcd VARCHAR(255),
    addvnm VARCHAR(255),
    area NUMERIC(18,4),
    contact_number VARCHAR(255),
    contact_user VARCHAR(255),
    id VARCHAR(255),
    immediately_transfer NUMERIC(18,4),
    lgtd NUMERIC(18,4),
    lttd NUMERIC(18,4),
    name VARCHAR(255),
    population BIGINT,
    prepare_transfer NUMERIC(18,4),
    roadtype VARCHAR(255),
    PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS ss_personnel_info (
    addvcd VARCHAR(255),
    addvnm VARCHAR(255),
    comments VARCHAR(255),
    full_name VARCHAR(255),
    id SERIAL,
    job VARCHAR(255),
    name VARCHAR(255),
    status INTEGER,
    tagid VARCHAR(255),
    tagname VARCHAR(255),
    tel VARCHAR(255),
    wechat_id VARCHAR(255),
    wechatwork_id VARCHAR(64),
    PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS ss_duty_schedule (
    actual_end TIMESTAMP,
    actual_start TIMESTAMP,
    duty_role VARCHAR(255),
    id SERIAL,
    is_manually_adjusted INTEGER,
    personnel_id INTEGER,
    personnel_name VARCHAR(255),
    personnel_tel VARCHAR(255),
    status VARCHAR(255),
    tm TIMESTAMP,
    PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS ss_warn_log (
    addvcd VARCHAR(255),
    addvnm VARCHAR(255),
    bsnm VARCHAR(255),
    duration INTEGER,
    handle_status VARCHAR(255),
    handle_time TIMESTAMP,
    hnnm VARCHAR(255),
    id BIGINT,
    lgtd NUMERIC(18,4),
    lttd NUMERIC(18,4),
    notify_fail_reason VARCHAR(255),
    resolve_time TIMESTAMP,
    rt_value NUMERIC(18,4),
    rvnm VARCHAR(255),
    send_status VARCHAR(255),
    send_target_type VARCHAR(255),
    stcd VARCHAR(255),
    stlc VARCHAR(255),
    stnm VARCHAR(255),
    threshold_value NUMERIC(18,4),
    tm TIMESTAMP,
    trigger_time TIMESTAMP,
    trigger_value NUMERIC(18,4),
    unit VARCHAR(255),
    warn_level INTEGER,
    warn_type VARCHAR(255),
    warn_type_count VARCHAR(255),
    PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS ss_basin (
    id           VARCHAR(64) PRIMARY KEY,
    basin_code   VARCHAR(64),
    basin_name   VARCHAR(100),
    parent_id    VARCHAR(64),
    basin_level  INTEGER,
    area_code    VARCHAR(32),
    basin_area   NUMERIC(18,4),
    river_name   VARCHAR(100),
    remark       VARCHAR(500),
    create_time  TIMESTAMP,
    update_time  TIMESTAMP
);

CREATE TABLE IF NOT EXISTS ss_sys_abac_scope (
    scope_key VARCHAR(64) NOT NULL,
    stcd      VARCHAR(32) NOT NULL,
    PRIMARY KEY (scope_key, stcd)
);
CREATE TABLE IF NOT EXISTS ss_sys_abac_scope_binding (
    scope_key   VARCHAR(64) PRIMARY KEY,
    role_ids    VARCHAR(1000) NOT NULL,
    policy_ver  VARCHAR(64),
    station_ver VARCHAR(64),
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO st_addvcd_d (addvcd, addvnm, parentcd, level) VALUES
    ('510600', '示范市', NULL, 1),
    ('510603', '青云区', '510600', 2),
    ('510604', '锦江县', '510600', 2),
    ('420100', '武汉市', '420000', 2),
    ('420200', '黄石市', '420000', 2)
ON CONFLICT (addvcd) DO UPDATE SET addvnm = EXCLUDED.addvnm, parentcd = EXCLUDED.parentcd, level = EXCLUDED.level;

INSERT INTO st_stbprp_b (stcd, stnm, sttp, bsnm, addvcd, rvnm, lgtd, lttd, comments) VALUES
    ('HL001', '青云水文站', 'ZQ', '青云河流域', '510603', '青云河', 104.08, 30.72, 'hydrolink联调'),
    ('HL002', '锦江口水文站', 'ZQ', '锦江流域', '510603', '锦江', 104.16, 30.66, 'hydrolink联调'),
    ('HL003', '澄江桥水位站', 'ZZ', '中游示范流域', '510604', '澄江', 104.22, 30.61, 'hydrolink联调'),
    ('HL004', '清河闸水位站', 'ZZ', '中游示范流域', '510604', '清河', 104.28, 30.58, 'hydrolink联调'),
    ('HL005', '望川雨量站', 'PP', '青云河流域', '510603', '青云河', 104.02, 30.78, 'hydrolink联调'),
    ('HL006', '飞霞雨量站', 'PP', '下游联防区', '510604', '白鹭河', 104.34, 30.55, 'hydrolink联调'),
    ('HL007', '云梦水库', 'RR', '青云河流域', '510603', '青云河', 104.05, 30.80, 'hydrolink联调'),
    ('HL008', '望川水库', 'RR', '下游联防区', '510604', '白鹭河', 104.30, 30.52, 'hydrolink联调'),
    ('HL009', '金沙湾水文站', 'ZQ', '青云河流域', '510603', '青云河', 104.12, 30.69, 'hydrolink联调'),
    ('HL010', '柳林渡水文站', 'ZP', '青云河流域', '510603', '青云河', 104.18, 30.74, 'hydrolink联调'),
    ('HL011', '黄石对照站', 'ZQ', '长江流域', '420200', '长江', 115.03, 30.20, 'ABAC对照站'),
    ('HL012', '武汉对照雨量站', 'PP', '长江流域', '420100', '长江', 114.30, 30.55, 'ABAC武汉站')
ON CONFLICT (stcd) DO UPDATE SET stnm = EXCLUDED.stnm, sttp = EXCLUDED.sttp, bsnm = EXCLUDED.bsnm,
    addvcd = EXCLUDED.addvcd, rvnm = EXCLUDED.rvnm, lgtd = EXCLUDED.lgtd, lttd = EXCLUDED.lttd, comments = EXCLUDED.comments;

INSERT INTO st_rvfcch_b (stcd, wrz, grz, grq) VALUES
    ('HL001', 7.50, 8.80, 620),
    ('HL002', 7.20, 8.50, 540),
    ('HL003', 6.80, 8.00, 410),
    ('HL004', 6.40, 7.60, 360),
    ('HL009', 7.80, 9.10, 700),
    ('HL010', 7.40, 8.60, 580),
    ('HL011', 18.50, 20.20, 28000)
ON CONFLICT (stcd) DO UPDATE SET wrz = EXCLUDED.wrz, grz = EXCLUDED.grz, grq = EXCLUDED.grq;

INSERT INTO st_rsvrfsr_b (stcd, fsltdz, fsltdw) VALUES
    ('HL007', 68.00, 8200),
    ('HL008', 66.00, 6100)
ON CONFLICT (stcd) DO UPDATE SET fsltdz = EXCLUDED.fsltdz, fsltdw = EXCLUDED.fsltdw;

INSERT INTO st_rsvrfcch_b (stcd, rsvrtp, normz, ckflz, dsflz, fldcp) VALUES
    ('HL007', '3', 62.00, 76.50, 75.00, 12600),
    ('HL008', '3', 60.00, 74.50, 73.00, 9800)
ON CONFLICT (stcd) DO UPDATE SET rsvrtp = EXCLUDED.rsvrtp, normz = EXCLUDED.normz,
    ckflz = EXCLUDED.ckflz, dsflz = EXCLUDED.dsflz, fldcp = EXCLUDED.fldcp;

INSERT INTO st_pptn_r (stcd, tm, drp, intv, pdr, dyp, wth)
SELECT s.stcd, gs,
       ROUND((CASE WHEN EXTRACT(HOUR FROM gs) BETWEEN 13 AND 18
                THEN 1.8 + (ABS(HASHTEXT(s.stcd || gs::text)) % 80) / 10.0
                ELSE (ABS(HASHTEXT(s.stcd || gs::text)) % 18) / 10.0 END)::numeric, 1),
       1, 1, ROUND((8 + (ABS(HASHTEXT(s.stcd)) % 20))::numeric, 1), '7'
FROM st_stbprp_b s
CROSS JOIN generate_series(date_trunc('hour', NOW()) - INTERVAL '8 days', date_trunc('hour', NOW()), INTERVAL '1 hour') gs
WHERE s.stcd LIKE 'HL%'
ON CONFLICT (stcd, tm) DO UPDATE SET drp = EXCLUDED.drp, intv = EXCLUDED.intv, pdr = EXCLUDED.pdr, dyp = EXCLUDED.dyp, wth = EXCLUDED.wth;

INSERT INTO st_river_r (stcd, tm, z, q, wptn, msqmt)
SELECT s.stcd, gs,
       ROUND((CASE s.stcd
               WHEN 'HL001' THEN 7.62 WHEN 'HL002' THEN 7.18 WHEN 'HL003' THEN 6.45
               WHEN 'HL004' THEN 5.92 WHEN 'HL009' THEN 8.05 WHEN 'HL010' THEN 7.36
               WHEN 'HL011' THEN 18.10 ELSE 6.20 END
           + SIN(EXTRACT(EPOCH FROM gs) / 18000.0) * 0.28
           + ((ABS(HASHTEXT(s.stcd || gs::text)) % 12) - 6) / 100.0)::numeric, 2),
       ROUND((CASE s.stcd
               WHEN 'HL001' THEN 486 WHEN 'HL002' THEN 352 WHEN 'HL003' THEN 268
               WHEN 'HL004' THEN 188 WHEN 'HL009' THEN 612 WHEN 'HL010' THEN 472
               WHEN 'HL011' THEN 18500 ELSE 120 END
           * (0.92 + (ABS(HASHTEXT(gs::text || s.stcd)) % 16) / 100.0))::numeric, 1),
       CASE WHEN EXTRACT(HOUR FROM gs) BETWEEN 14 AND 20 THEN '5' ELSE '4' END, '1'
FROM st_stbprp_b s
CROSS JOIN generate_series(date_trunc('hour', NOW()) - INTERVAL '8 days', date_trunc('hour', NOW()), INTERVAL '1 hour') gs
WHERE s.stcd IN ('HL001','HL002','HL003','HL004','HL009','HL010','HL011')
ON CONFLICT (stcd, tm) DO UPDATE SET z = EXCLUDED.z, q = EXCLUDED.q, wptn = EXCLUDED.wptn, msqmt = EXCLUDED.msqmt;

INSERT INTO st_rsvr_r (stcd, tm, rz, inq, w, blrz, otq, rwptn, inqdr, msqmt)
SELECT s.stcd, gs,
       ROUND((CASE s.stcd WHEN 'HL007' THEN 68.35 ELSE 64.20 END + SIN(EXTRACT(EPOCH FROM gs) / 22000.0) * 0.18)::numeric, 2),
       ROUND((CASE s.stcd WHEN 'HL007' THEN 86 ELSE 48 END * (0.9 + (ABS(HASHTEXT(gs::text)) % 20) / 100.0))::numeric, 1),
       ROUND((CASE s.stcd WHEN 'HL007' THEN 8650 ELSE 5420 END + SIN(EXTRACT(EPOCH FROM gs) / 26000.0) * 80)::numeric, 0),
       CASE s.stcd WHEN 'HL007' THEN 62.00 ELSE 60.00 END,
       ROUND((CASE s.stcd WHEN 'HL007' THEN 52 ELSE 61 END)::numeric, 1),
       '4', 1, '1'
FROM st_stbprp_b s
CROSS JOIN generate_series(date_trunc('hour', NOW()) - INTERVAL '8 days', date_trunc('hour', NOW()), INTERVAL '1 hour') gs
WHERE s.stcd IN ('HL007','HL008')
ON CONFLICT (stcd, tm) DO UPDATE SET rz = EXCLUDED.rz, inq = EXCLUDED.inq, w = EXCLUDED.w, blrz = EXCLUDED.blrz, otq = EXCLUDED.otq, rwptn = EXCLUDED.rwptn;

INSERT INTO ss_map_feature (id, layer_code, feature_type, name, subtype, addvcd, addvnm, lgtd, lttd, address, contact_user, contact_number, population, density, children, elderly, area, extra_json, status, remark, create_time, update_time) VALUES
    ('MF3002A', 3002, 'waterlog', '建设路下穿隧道', '内涝点', '510603', '青云区', 104.091, 30.701, '青云区建设路', '周巡查', '13800001001', NULL, NULL, NULL, NULL, NULL, '{"depth":0.35}', 1, '易涝点', NOW(), NOW()),
    ('MF3002B', 3002, 'waterlog', '锦江路低洼段', '内涝点', '510604', '锦江县', 104.171, 30.652, '锦江县锦江路', '吴巡查', '13800001002', NULL, NULL, NULL, NULL, NULL, '{"depth":0.22}', 1, '易涝点', NOW(), NOW()),
    ('MF3007A', 3007, 'park', '青云湿地公园', '湿地公园', '510603', '青云区', 104.075, 30.735, '青云区滨河路', '公园管理处', '13800001003', NULL, NULL, NULL, NULL, 86.5, NULL, 1, NULL, NOW(), NOW()),
    ('MF3007B', 3007, 'park', '锦江湿地公园', '湿地公园', '510604', '锦江县', 104.188, 30.641, '锦江县滨江路', '公园管理处', '13800001004', NULL, NULL, NULL, NULL, 54.2, NULL, 1, NULL, NOW(), NOW()),
    ('MF3008A', 3008, 'hospital', '示范市第一人民医院', '医院', '510603', '青云区', 104.102, 30.708, '青云区人民路 18 号', '急诊科', '0830-1200001', NULL, NULL, NULL, NULL, NULL, '{"beds":860}', 1, NULL, NOW(), NOW()),
    ('MF3008B', 3008, 'hospital', '锦江县人民医院', '医院', '510604', '锦江县', 104.165, 30.658, '锦江县健康路 6 号', '急诊科', '0830-1200002', NULL, NULL, NULL, NULL, NULL, '{"beds":420}', 1, NULL, NOW(), NOW()),
    ('MF3008C', 3008, 'clinic', '望川社区卫生服务中心', '诊所', '510604', '锦江县', 104.241, 30.612, '望川镇卫生路', '值班医生', '0830-1200003', NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, NOW(), NOW()),
    ('MF3009A', 3009, 'school', '青云实验小学', '小学', '510603', '青云区', 104.098, 30.715, '青云区学府路', '校长办', '0830-2000001', 1860, NULL, NULL, NULL, NULL, NULL, 1, NULL, NOW(), NOW()),
    ('MF3009B', 3009, 'school', '锦江中学', '中学', '510604', '锦江县', 104.176, 30.649, '锦江县育才路', '校长办', '0830-2000002', 2420, NULL, NULL, NULL, NULL, NULL, 1, NULL, NOW(), NOW()),
    ('MF3010A', 3010, 'mall', '青云万达广场', '商超', '510603', '青云区', 104.110, 30.698, '青云区中心街', '物业', '0830-3000001', NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, NOW(), NOW()),
    ('MF3011A', 3011, 'station', '示范市客运中心', '车站', '510603', '青云区', 104.085, 30.690, '青云区站前路', '值班室', '0830-4000001', NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, NOW(), NOW()),
    ('MF3012A', 3012, 'gas', '中石油青云加油站', '加油站', '510603', '青云区', 104.120, 30.688, '青云区环城路', '站长', '0830-5000001', NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, NOW(), NOW()),
    ('MF3013A', 3013, 'bank', '工商银行青云支行', '银行', '510603', '青云区', 104.106, 30.704, '青云区金融街', '值班', '0830-6000001', NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, NOW(), NOW()),
    ('MF3014A', 3014, 'restaurant', '江畔食府', '餐馆', '510603', '青云区', 104.099, 30.706, '青云区滨河路 9 号', '店长', '0830-7000001', NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, NOW(), NOW()),
    ('MF3015A', 3015, 'hotel', '青云宾馆', '住宿', '510603', '青云区', 104.108, 30.711, '青云区迎宾路', '前台', '0830-8000001', NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, NOW(), NOW()),
    ('MF3016A', 3016, 'scenic', '青云山风景区', '景点', '510603', '青云区', 104.060, 30.760, '青云区青云山', '景区办', '0830-9000001', NULL, NULL, NULL, NULL, 12.4, NULL, 1, NULL, NOW(), NOW()),
    ('MF3016B', 3016, 'park', '锦江滨江公园', '公园', '510604', '锦江县', 104.182, 30.645, '锦江县滨江路', '公园办', '0830-9000002', NULL, NULL, NULL, NULL, 8.6, NULL, 1, NULL, NOW(), NOW()),
    ('MF3017A', 3017, 'charge', '城南充电站', '充电站', '510603', '青云区', 104.125, 30.682, '青云区城南大道', '值班', '0830-9100001', NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, NOW(), NOW()),
    ('MF3018A', 3018, 'port', '锦江货运码头', '港口码头', '510604', '锦江县', 104.195, 30.638, '锦江县港区路', '调度', '0830-9200001', NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, NOW(), NOW()),
    ('MF4001A', 4001, 'census', '示范市', '人口普查', '510600', '示范市', 104.120, 30.680, NULL, NULL, NULL, 3252619, 611, 490447, 370487, 5324, NULL, 1, NULL, NOW(), NOW()),
    ('MF4001B', 4001, 'census', '青云区', '人口普查', '510603', '青云区', 104.100, 30.710, NULL, NULL, NULL, 656760, 1083, 96313, 62483, 606, NULL, 1, NULL, NOW(), NOW()),
    ('MF4001C', 4001, 'census', '锦江县', '人口普查', '510604', '锦江县', 104.180, 30.650, NULL, NULL, NULL, 639125, 504, 102195, 71220, 1268, NULL, 1, NULL, NOW(), NOW()),
    ('MF4001D', 4001, 'census', '武汉市', '人口普查', '420100', '武汉市', 114.300, 30.550, NULL, NULL, NULL, 12326518, 1438, 1680000, 1920000, 8569, NULL, 1, NULL, NOW(), NOW())
ON CONFLICT (id) DO UPDATE SET layer_code = EXCLUDED.layer_code, feature_type = EXCLUDED.feature_type,
    name = EXCLUDED.name, subtype = EXCLUDED.subtype, addvcd = EXCLUDED.addvcd, addvnm = EXCLUDED.addvnm,
    lgtd = EXCLUDED.lgtd, lttd = EXCLUDED.lttd, address = EXCLUDED.address, contact_user = EXCLUDED.contact_user,
    contact_number = EXCLUDED.contact_number, population = EXCLUDED.population, density = EXCLUDED.density,
    children = EXCLUDED.children, elderly = EXCLUDED.elderly, area = EXCLUDED.area, extra_json = EXCLUDED.extra_json,
    status = EXCLUDED.status, remark = EXCLUDED.remark, update_time = NOW();

INSERT INTO ss_dangerarea_info (id, stcd, name, addvcd, addvnm, village, lgtd, lttd, risk_level, ditch_name, prepare_transfer, immediately_transfer, converge_intv) VALUES
    ('DA001', 'HL005', '青云河中游危险区', '510603', '青云区', '青云村', '104.06', '30.73', '高', '青云沟', '30', '50', '1'),
    ('DA002', 'HL006', '白鹭河低洼危险区', '510604', '锦江县', '飞霞村', '104.32', '30.56', '中', '白鹭沟', '28', '45', '1'),
    ('DA003', 'HL001', '金沙湾沿岸危险区', '510603', '青云区', '金沙村', '104.12', '30.69', '高', '青云河', '32', '52', '1')
ON CONFLICT (stcd) DO UPDATE SET id = EXCLUDED.id, name = EXCLUDED.name, addvcd = EXCLUDED.addvcd,
    addvnm = EXCLUDED.addvnm, village = EXCLUDED.village, lgtd = EXCLUDED.lgtd, lttd = EXCLUDED.lttd,
    risk_level = EXCLUDED.risk_level, ditch_name = EXCLUDED.ditch_name;

INSERT INTO ss_hexinzhouisland_info (id, name, address, addvcd, addvnm, area, lgtd, lttd, population, contact_user, contact_number, roadtype, prepare_transfer, immediately_transfer) VALUES
    ('IS001', '青云洲', '青云河中游', '510603', '青云区', 1.26, 104.095, 30.718, 860, '洲长 刘平', '13800002001', '漫水桥', 0.8, 1.2),
    ('IS002', '锦江洲', '锦江下游', '510604', '锦江县', 0.84, 104.178, 30.644, 420, '洲长 陈勇', '13800002002', '渡船', 0.6, 1.0)
ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, address = EXCLUDED.address, addvcd = EXCLUDED.addvcd,
    addvnm = EXCLUDED.addvnm, area = EXCLUDED.area, lgtd = EXCLUDED.lgtd, lttd = EXCLUDED.lttd,
    population = EXCLUDED.population, contact_user = EXCLUDED.contact_user, contact_number = EXCLUDED.contact_number;

INSERT INTO ss_basin (id, basin_code, basin_name, parent_id, basin_level, area_code, basin_area, river_name, remark, create_time, update_time) VALUES
    ('basin_qy', 'BS01', '青云河流域', NULL, 1, '510603', 860.0000, '青云河', 'hydrolink联调', NOW(), NOW()),
    ('basin_jj', 'BS02', '锦江流域', NULL, 1, '510603', 540.0000, '锦江', 'hydrolink联调', NOW(), NOW()),
    ('basin_zy', 'BS03', '中游示范流域', NULL, 1, '510604', 720.0000, '澄江', 'hydrolink联调', NOW(), NOW()),
    ('basin_xy', 'BS04', '下游联防区', NULL, 1, '510604', 410.0000, '白鹭河', 'hydrolink联调', NOW(), NOW())
ON CONFLICT (id) DO UPDATE SET basin_name = EXCLUDED.basin_name, river_name = EXCLUDED.river_name, update_time = NOW();

INSERT INTO ss_personnel_info (id, name, full_name, tel, job, addvcd, addvnm, status, comments) VALUES
    (9001, '王建华', '王建华', '13907110001', '带班领导', '510600', '示范市', 1, 'hydrolink值班'),
    (9002, '李明轩', '李明轩', '13907110002', '主班', '510600', '示范市', 1, 'hydrolink值班'),
    (9003, '赵倩', '赵倩', '13907110003', '副班', '510600', '示范市', 1, 'hydrolink值班'),
    (9004, '刘长顺', '刘长顺', '13907110004', '司机', '510600', '示范市', 1, 'hydrolink值班')
ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, full_name = EXCLUDED.full_name, tel = EXCLUDED.tel, job = EXCLUDED.job, status = EXCLUDED.status;

INSERT INTO ss_duty_schedule (id, tm, personnel_id, personnel_name, personnel_tel, status, duty_role, is_manually_adjusted) VALUES
    (9101, date_trunc('day', NOW()) + INTERVAL '8 hour', 9001, '王建华', '13907110001', '值班中', '带班领导', 0),
    (9102, date_trunc('day', NOW()) + INTERVAL '8 hour', 9002, '李明轩', '13907110002', '值班中', '主班', 0),
    (9103, date_trunc('day', NOW()) + INTERVAL '8 hour', 9003, '赵倩', '13907110003', '值班中', '副班', 0),
    (9104, date_trunc('day', NOW()) + INTERVAL '8 hour', 9004, '刘长顺', '13907110004', '值班中', '司机', 0)
ON CONFLICT (id) DO UPDATE SET tm = EXCLUDED.tm, personnel_name = EXCLUDED.personnel_name,
    personnel_tel = EXCLUDED.personnel_tel, status = EXCLUDED.status, duty_role = EXCLUDED.duty_role;

INSERT INTO ss_warn_log (id, stcd, stnm, tm, trigger_value, rt_value, threshold_value, unit, warn_level, warn_type,
                         addvcd, addvnm, trigger_time, send_status, handle_status, duration, lgtd, lttd, rvnm, bsnm, stlc) VALUES
    (9201, 'HL001', '青云水文站', NOW() - INTERVAL '40 minute', 7.62, 7.62, 7.50, 'm', 2, '水位超警戒',
     '510603', '青云区', NOW() - INTERVAL '40 minute', '已发送', '未确认', 40, 104.08, 30.72, '青云河', '青云河流域', '青云区'),
    (9202, 'HL009', '金沙湾水文站', NOW() - INTERVAL '25 minute', 8.05, 8.05, 7.80, 'm', 2, '水位超警戒',
     '510603', '青云区', NOW() - INTERVAL '25 minute', '已发送', '处置中', 25, 104.12, 30.69, '青云河', '青云河流域', '青云区'),
    (9203, 'HL005', '望川雨量站', NOW() - INTERVAL '15 minute', 36.5, 36.5, 30.0, 'mm', 3, '1小时雨量超警',
     '510603', '青云区', NOW() - INTERVAL '15 minute', '已发送', '未确认', 15, 104.02, 30.78, '青云河', '青云河流域', '青云区'),
    (9204, 'HL007', '云梦水库', NOW() - INTERVAL '55 minute', 68.35, 68.35, 68.00, 'm', 2, '水库超汛限',
     '510603', '青云区', NOW() - INTERVAL '55 minute', '已发送', '已确认', 55, 104.05, 30.80, '青云河', '青云河流域', '青云区'),
    (9205, 'HL002', '锦江口水文站', NOW() - INTERVAL '3 hour', 7.18, 7.18, 7.20, 'm', 4, '水位接近警戒',
     '510603', '青云区', NOW() - INTERVAL '3 hour', '已发送', '已办结', 80, 104.16, 30.66, '锦江', '锦江流域', '青云区'),
    (9206, 'HL011', '黄石对照站', NOW() - INTERVAL '20 minute', 18.10, 18.10, 18.50, 'm', 3, '水位接近警戒',
     '420200', '黄石市', NOW() - INTERVAL '20 minute', '已发送', '未确认', 20, 115.03, 30.20, '长江', '长江流域', '黄石市')
ON CONFLICT (id) DO UPDATE SET rt_value = EXCLUDED.rt_value, handle_status = EXCLUDED.handle_status,
    trigger_time = EXCLUDED.trigger_time, tm = EXCLUDED.tm;

INSERT INTO ss_sys_dict (id, pid, dict_type, name, value, description, sort) VALUES
    ('dict_wms_hydrolink', '0', 'wmsServices', '地图路径', '{"ip":"/api","loadAreaServices":"","floodIP":"","gaoQingIP":""}', 'hydrolink 等值面服务根路径', 1),
    ('dict_image_bounds', '0', 'imageBounds', '降雨等值面', '[[30.95, 103.70], [30.30, 104.45]]', '预报等值面覆盖范围', 1),
    ('dict_map_coordinates', '0', 'mapCoordinates', '地图坐标', '[[30.95, 103.70], [30.30, 104.45]]', '地图坐标范围', 1),
    ('dict_model_forecast', '0', 'modelForecast', '模式预报', '{"grid5km":true,"caiyun":true,"Meteorological":true}', '综合服务预报来源开关', 1)
ON CONFLICT (id) DO UPDATE SET dict_type = EXCLUDED.dict_type, name = EXCLUDED.name, value = EXCLUDED.value,
    description = EXCLUDED.description, sort = EXCLUDED.sort;

INSERT INTO sys_portal_config (system_code, config_key, config_value, config_name, config_group, sort, description) VALUES
    ('hydrolink', 'wmsServices', '{"ip":"/api","loadAreaServices":"","floodIP":"","gaoQingIP":""}', '地图服务根路径', 'map', 5, '等值面图片走 /api/contour'),
    ('hydrolink', 'imageBounds', '[[30.95, 103.70], [30.30, 104.45]]', '预报等值面范围', 'map', 6, 'Leaflet imageOverlay bounds')
ON CONFLICT (system_code, config_key) DO UPDATE SET config_value = EXCLUDED.config_value;

INSERT INTO ss_sys_menu (id, name, pid, icon, path, is_show, sort, type, component, permission, sys_id) VALUES
    ('hydrolink_btn_warn_publish', '预警发布', 'hydrolink_radar', NULL, NULL, 0, 1, 4, NULL, 'hydrolink:warn:publish', 'hydrolink'),
    ('hydrolink_btn_warn_handle',  '报警处置', 'hydrolink_cockpit', NULL, NULL, 0, 1, 4, NULL, 'hydrolink:warn:handle', 'hydrolink'),
    ('hydrolink_btn_duty_handover','值班交接', 'hydrolink_cockpit', NULL, NULL, 0, 2, 4, NULL, 'hydrolink:duty:handover', 'hydrolink'),
    ('hydrolink_btn_fcst_run',     '预报计算', 'hydrolink_single', NULL, NULL, 0, 1, 4, NULL, 'hydrolink:fcst:run', 'hydrolink'),
    ('hydrolink_btn_layer_query',  '图层查询', 'hydrolink_home', NULL, NULL, 0, 1, 4, NULL, 'hydrolink:layer:query', 'hydrolink')
ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, pid = EXCLUDED.pid, permission = EXCLUDED.permission,
    sys_id = EXCLUDED.sys_id, type = EXCLUDED.type, is_show = EXCLUDED.is_show;

DELETE FROM ss_sys_roles_menus WHERE menu_id LIKE 'hydrolink_btn_%';
INSERT INTO ss_sys_roles_menus (id, menu_id, role_id)
SELECT 'rm_admin_' || id, id, 'role_admin' FROM ss_sys_menu WHERE id LIKE 'hydrolink_btn_%'
ON CONFLICT (id) DO NOTHING;
INSERT INTO ss_sys_roles_menus (id, menu_id, role_id) VALUES
    ('rm_operator_warn_handle', 'hydrolink_btn_warn_handle', 'role_operator'),
    ('rm_operator_duty_handover', 'hydrolink_btn_duty_handover', 'role_operator'),
    ('rm_operator_fcst_run', 'hydrolink_btn_fcst_run', 'role_operator'),
    ('rm_operator_layer_query', 'hydrolink_btn_layer_query', 'role_operator'),
    ('rm_viewer_layer_query', 'hydrolink_btn_layer_query', 'role_viewer')
ON CONFLICT (id) DO NOTHING;

INSERT INTO ss_sys_data_policy (id, name, description, expression, priority, effect, role_id) VALUES
    ('policy_operator_hydrolink', '操作员示范区站点', '允许示范市 510603/510604 与武汉 420100', 'region_code:510603 OR region_code:510604 OR region_code:420100', 90, 'ALLOW', 'role_operator'),
    ('policy_viewer_hydrolink', '观察员示范区站点', '允许示范市 510603/510604 与武汉 420100', 'region_code:510603 OR region_code:510604 OR region_code:420100', 90, 'ALLOW', 'role_viewer')
ON CONFLICT (id) DO UPDATE SET expression = EXCLUDED.expression, description = EXCLUDED.description;

SELECT setval(pg_get_serial_sequence('ss_personnel_info', 'id'), GREATEST((SELECT COALESCE(MAX(id), 1) FROM ss_personnel_info), 1));
SELECT setval(pg_get_serial_sequence('ss_duty_schedule', 'id'), GREATEST((SELECT COALESCE(MAX(id), 1) FROM ss_duty_schedule), 1));
