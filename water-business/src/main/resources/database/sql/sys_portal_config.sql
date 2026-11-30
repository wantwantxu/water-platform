-- ===== 门户参数配置表 =====
-- 通用系统级参数存储，供各前端门户应用（hydrolink-ui 等）读取雨量阈值、地图参数等配置。
-- 管理端在 datahub-ui「门户参数配置」界面维护；门户端通过 /ss/portalConfig/getBySystem 拉取。
CREATE TABLE IF NOT EXISTS sys_portal_config (
    id            bigserial    PRIMARY KEY,
    system_code   varchar(64)  NOT NULL,           -- 归属系统编码（hydrolink / waterhub ...）
    config_key    varchar(128) NOT NULL,            -- 参数键（rainWarn_1h / map_center ...）
    config_value  text,                             -- 参数值（JSON 字符串，兼容结构化参数）
    config_name   varchar(128),                     -- 参数中文名（界面展示）
    config_group  varchar(64),                      -- 分组（rainWarn / map，界面分组展示）
    sort          int4         DEFAULT 0,
    description   varchar(255),
    CONSTRAINT sys_portal_config_uk UNIQUE (system_code, config_key)
);

COMMENT ON TABLE  sys_portal_config IS '门户参数配置';
COMMENT ON COLUMN sys_portal_config.system_code  IS '归属系统编码（hydrolink / waterhub 等）';
COMMENT ON COLUMN sys_portal_config.config_key   IS '参数键（如 rainWarn_1h / map_center）';
COMMENT ON COLUMN sys_portal_config.config_value IS '参数值（JSON 字符串）';
COMMENT ON COLUMN sys_portal_config.config_name  IS '参数中文名（界面展示）';
COMMENT ON COLUMN sys_portal_config.config_group IS '分组（rainWarn / map 等）';
COMMENT ON COLUMN sys_portal_config.sort         IS '排序';
COMMENT ON COLUMN sys_portal_config.description  IS '描述';

-- ===== 预置数据：hydrolink 雨量预警阈值（替换 hydrolink-ui 中硬编码的 30/50/100mm）=====
INSERT INTO sys_portal_config (system_code, config_key, config_value, config_name, config_group, sort, description) VALUES
('hydrolink', 'rainWarn_1h', '30', '1小时雨量阈值(mm)', 'rainWarn', 1, '1小时降雨超过此值视为超警'),
('hydrolink', 'rainWarn_3h', '50', '3小时雨量阈值(mm)', 'rainWarn', 2, '3小时降雨超过此值视为超警'),
('hydrolink', 'rainWarn_6h', '100','6小时雨量阈值(mm)', 'rainWarn', 3, '6小时降雨超过此值视为超警'),
('hydrolink', 'map_center',  '[31.02, 104.5]',     '地图中心点(纬度,经度)', 'map', 1, '地图初始中心坐标 [lat, lng]'),
('hydrolink', 'map_zoom',    '7',                   '地图初始缩放级别',       'map', 2, '地图初始 zoom'),
('hydrolink', 'map_bounds',  '[[30.364372, 102.846724], [29.403175, 104.505562]]', '地图边界范围', 'map', 3, '地图可视范围 [[southWestLat, southWestLng], [northEastLat, northEastLng]]'),
('hydrolink', 'map_lock',    'true',                '是否锁定地图区域',       'map', 4, 'true=锁定在边界范围内(不可拖出)，false=不锁定')
ON CONFLICT (system_code, config_key) DO NOTHING;
