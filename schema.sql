-- ============================================================
-- 建表脚本（PostgreSQL）
-- 汇总全部 CREATE TABLE / INDEX / ALTER / COMMENT / EXTENSION 语句，
-- 按依赖顺序排列，与 init_data.sql 字段结构完全一致。
-- 全部使用 IF NOT EXISTS / IF EXISTS，可重复执行。
-- 配套顺序：先 psql -f schema.sql，再 psql -f init_data.sql
-- ============================================================


-- ---------- 建表：postgres_demo_init.sql (32 条) ----------
-- common-auth + ABAC 本地演示数据（PostgreSQL）
CREATE EXTENSION IF NOT EXISTS pgcrypto;
CREATE TABLE IF NOT EXISTS ss_sys_user (
    id VARCHAR(64) PRIMARY KEY,
    email VARCHAR(255),
    status SMALLINT NOT NULL DEFAULT 1,
    password VARCHAR(255) NOT NULL,
    username VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(50),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    password_modified_date TIMESTAMP,
    name VARCHAR(100),
    sex VARCHAR(10),
    login_date TIMESTAMP,
    login_ip VARCHAR(64),
    last_login_date TIMESTAMP,
    last_login_ip VARCHAR(64),
    last_failed_login_date TIMESTAMP,
    failed_login_attempts BIGINT DEFAULT 0,
    lockout INTEGER DEFAULT 0,
    lockout_date TIMESTAMP,
    wechat_id VARCHAR(100),
    comments VARCHAR(1000),
    addvcd VARCHAR(50)
);
CREATE TABLE IF NOT EXISTS ss_sys_dept (
    id VARCHAR(64) PRIMARY KEY,
    name VARCHAR(100),
    pid VARCHAR(64),
    status INTEGER DEFAULT 1,
    create_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS ss_sys_users_depts (
    id VARCHAR(64) PRIMARY KEY,
    user_id VARCHAR(64) NOT NULL,
    dept_id VARCHAR(64) NOT NULL,
    UNIQUE (user_id, dept_id)
);
CREATE TABLE IF NOT EXISTS ss_sys_role (
    id VARCHAR(64) PRIMARY KEY,
    name VARCHAR(100),
    description VARCHAR(500),
    data_scope VARCHAR(50),
    create_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_date TIMESTAMP
);
CREATE TABLE IF NOT EXISTS ss_sys_users_roles (
    id VARCHAR(64) PRIMARY KEY,
    user_id VARCHAR(64) NOT NULL,
    role_id VARCHAR(64) NOT NULL,
    UNIQUE (user_id, role_id)
);
CREATE TABLE IF NOT EXISTS ss_sys_system (
    id VARCHAR(64) PRIMARY KEY,
    name VARCHAR(100),
    code VARCHAR(100),
    icon VARCHAR(100),
    description VARCHAR(500),
    sort INTEGER DEFAULT 0,
    status INTEGER DEFAULT 1,
    create_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS ss_sys_menu (
    id VARCHAR(64) PRIMARY KEY,
    name VARCHAR(100),
    pid VARCHAR(64),
    icon VARCHAR(100),
    path VARCHAR(255),
    is_show INTEGER DEFAULT 1,
    create_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    permission VARCHAR(150),
    sort INTEGER DEFAULT 0,
    type INTEGER,
    component VARCHAR(255),
    sys_id VARCHAR(64) DEFAULT '0'
);
CREATE TABLE IF NOT EXISTS ss_sys_roles_menus (
    id VARCHAR(64) PRIMARY KEY,
    menu_id VARCHAR(64) NOT NULL,
    role_id VARCHAR(64) NOT NULL,
    UNIQUE (role_id, menu_id)
);
CREATE TABLE IF NOT EXISTS ss_sys_dict (
    id VARCHAR(64) PRIMARY KEY,
    pid VARCHAR(64),
    dict_type VARCHAR(100),
    name VARCHAR(200),
    value VARCHAR(1000),
    description VARCHAR(500),
    create_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_date TIMESTAMP,
    sort INTEGER DEFAULT 0
);
CREATE TABLE IF NOT EXISTS ss_sys_data_policy (
    id VARCHAR(36) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    expression TEXT NOT NULL,
    priority INTEGER DEFAULT 0,
    effect VARCHAR(10) DEFAULT 'ALLOW',
    role_id VARCHAR(36),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS ss_sys_operation_log (
    id BIGSERIAL PRIMARY KEY,
    user_id VARCHAR(64),
    username VARCHAR(100),
    ip_address VARCHAR(64),
    user_agent TEXT,
    module VARCHAR(100),
    operation VARCHAR(100),
    request_uri VARCHAR(255),
    request_method VARCHAR(20),
    class_method VARCHAR(255),
    request_params TEXT,
    response_data TEXT,
    log_type VARCHAR(30),
    status VARCHAR(10),
    error_msg TEXT,
    cost_time_ms BIGINT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS st_stbprp_b (
    stcd VARCHAR(32) PRIMARY KEY,
    stnm VARCHAR(255),
    sttp VARCHAR(32),
    bsnm VARCHAR(255),
    bscd VARCHAR(32),
    addvcd VARCHAR(50),
    rvnm VARCHAR(255),
    lgtd DOUBLE PRECISION,
    lttd DOUBLE PRECISION
);
CREATE TABLE IF NOT EXISTS st_river_r (
    stcd VARCHAR(32) NOT NULL,
    tm TIMESTAMP NOT NULL,
    z NUMERIC(18, 4),
    q NUMERIC(18, 4),
    xsa NUMERIC(18, 4),
    xsavv NUMERIC(18, 4),
    xsmxv NUMERIC(18, 4),
    flwchrcd VARCHAR(32),
    wptn VARCHAR(32),
    msqmt VARCHAR(32),
    msamt VARCHAR(32),
    msvmt VARCHAR(32),
    PRIMARY KEY (stcd, tm)
);
CREATE TABLE IF NOT EXISTS st_zqrl_b (
    stcd VARCHAR(32) NOT NULL,
    lnnm VARCHAR(100),
    bgtm TIMESTAMP,
    ptno NUMERIC(18, 4),
    z NUMERIC(18, 4),
    q NUMERIC(18, 4),
    comments VARCHAR(500),
    moditime TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (stcd, lnnm, bgtm, ptno)
);
CREATE TABLE IF NOT EXISTS st_zvarl_b (
    stcd VARCHAR(32) NOT NULL,
    mstm TIMESTAMP,
    ptno NUMERIC(18, 4),
    rz NUMERIC(18, 4),
    w NUMERIC(18, 4),
    wsfa NUMERIC(18, 4),
    moditime TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (stcd, mstm, ptno)
);
CREATE TABLE IF NOT EXISTS ss_video_org (
    id VARCHAR(64) PRIMARY KEY,
    parent_id VARCHAR(64),
    name VARCHAR(200),
    node_type VARCHAR(30),
    platform_type VARCHAR(30),
    device_type VARCHAR(50),
    channel_no VARCHAR(50),
    ip VARCHAR(64),
    status INTEGER DEFAULT 1,
    stream_url VARCHAR(500),
    stcd VARCHAR(32),
    sort INTEGER DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS ss_video_platform (
    id VARCHAR(64) PRIMARY KEY,
    name VARCHAR(200),
    platform_type VARCHAR(30),
    host VARCHAR(255),
    app_key VARCHAR(255),
    app_secret VARCHAR(255),
    enabled INTEGER DEFAULT 1,
    last_sync_time TIMESTAMP,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
-- ABAC 条件求值索引
CREATE INDEX IF NOT EXISTS idx_st_stbprp_b_sttp ON st_stbprp_b(sttp);
CREATE INDEX IF NOT EXISTS idx_st_stbprp_b_addvcd ON st_stbprp_b(addvcd);
CREATE INDEX IF NOT EXISTS idx_st_stbprp_b_bsnm ON st_stbprp_b(bsnm);
CREATE INDEX IF NOT EXISTS idx_st_stbprp_b_rvnm ON st_stbprp_b(rvnm);
CREATE INDEX IF NOT EXISTS idx_st_stbprp_b_bscd ON st_stbprp_b(bscd);
CREATE TABLE IF NOT EXISTS ss_sys_abac_scope (
    scope_key VARCHAR(64) NOT NULL,
    stcd      VARCHAR(32) NOT NULL,
    PRIMARY KEY (scope_key, stcd)
);
CREATE INDEX IF NOT EXISTS idx_ss_sys_abac_scope_stcd ON ss_sys_abac_scope(stcd);
CREATE TABLE IF NOT EXISTS ss_sys_abac_scope_binding (
    scope_key   VARCHAR(64) PRIMARY KEY,
    role_ids    VARCHAR(1000) NOT NULL,
    policy_ver  VARCHAR(64),
    station_ver VARCHAR(64),
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_ss_sys_abac_scope_binding_role ON ss_sys_abac_scope_binding(role_ids);
-- 修复雨情服务：补齐初始化脚本遗漏的三张表（行政区划 / 流域 / 流域站点权重）
CREATE TABLE IF NOT EXISTS st_addvcd_d (
    addvcd   VARCHAR(32) PRIMARY KEY,
    addvnm   VARCHAR(100),
    parentcd VARCHAR(32),
    level    SMALLINT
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
CREATE TABLE IF NOT EXISTS ss_basin_rain_station_weight (
    id           VARCHAR(64) PRIMARY KEY,
    basin_id     VARCHAR(64),
    stcd         VARCHAR(32),
    weight_value NUMERIC(18,6),
    polygon_area NUMERIC(18,4),
    weight_type  VARCHAR(32),
    remark       VARCHAR(500),
    create_time  TIMESTAMP,
    update_time  TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_ss_basin_rs_weight_basin ON ss_basin_rain_station_weight(basin_id);
CREATE INDEX IF NOT EXISTS idx_ss_basin_rs_weight_stcd ON ss_basin_rain_station_weight(stcd);

-- ---------- 建表：hydrolink_portal_init.sql (13 条) ----------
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

-- ---------- 建表：ss_iot_thing_model.sql (29 条) ----------
-- ===== 物模型管理（ThingModel / TSL）=====
-- 物联网「物模型」配置：定义设备的产品物模型，含属性（Properties）、事件（Events）、服务（Services）。
-- 命名遵循 ss_模块_功能 规则；管理端在 datahub-ui「物联网管理 → 物模型」界面维护。
-- 方言：与 sys_portal_config.sql 保持一致（PostgreSQL：bigserial + COMMENT ON）。

-- ===== 1) 物模型主表 =====
CREATE TABLE IF NOT EXISTS ss_iot_thing_model (
    id            bigserial    PRIMARY KEY,
    model_code    varchar(64)  NOT NULL,             -- 模型编码（如 water_level_meter）
    model_name    varchar(128) NOT NULL,             -- 模型名称
    product_key   varchar(128),                      -- 产品标识（TSL profile.productKey）
    category      varchar(64),                       -- 设备分类（水位计/流量计/雨量计 ...）
    version       varchar(32)  DEFAULT '1.0',        -- 版本号
    description   varchar(500),                      -- 描述
    create_time   timestamp     DEFAULT CURRENT_TIMESTAMP,
    update_time   timestamp     DEFAULT CURRENT_TIMESTAMP,
    create_by     varchar(64),
    update_by     varchar(64),
    CONSTRAINT ss_iot_thing_model_uk UNIQUE (model_code)
);
COMMENT ON TABLE  ss_iot_thing_model IS '物模型（设备产品物模型定义）';
COMMENT ON COLUMN ss_iot_thing_model.model_code  IS '模型编码（业务唯一）';
COMMENT ON COLUMN ss_iot_thing_model.model_name  IS '模型名称';
COMMENT ON COLUMN ss_iot_thing_model.product_key IS '产品标识（TSL profile.productKey）';
COMMENT ON COLUMN ss_iot_thing_model.category    IS '设备分类';
COMMENT ON COLUMN ss_iot_thing_model.version     IS '版本号';
COMMENT ON COLUMN ss_iot_thing_model.description IS '描述';
-- ===== 2) 属性表 =====
-- value_source：device_upload 设备上传 / calc 计算生成 / system 系统生成 / manual 人工录入
-- calc_method：java_bean / expression / sql / python / script（仅 value_source=calc 时有值）
-- calc_config：按 calc_method 存不同内容的 JSON（className+methodName / expression / datasource+sql / script）
-- specs：struct/array 嵌套结构 JSON（叶子类型为 NULL）
CREATE TABLE IF NOT EXISTS ss_iot_thing_property (
    id            bigserial    PRIMARY KEY,
    model_id      int8         NOT NULL,             -- 物模型 ID
    identifier    varchar(64)  NOT NULL,             -- 标识符（如 water_level）
    name          varchar(128),                      -- 名称
    data_type     varchar(32)  NOT NULL,             -- double/int/string/bool/enum/struct/array
    specs         text,                              -- 嵌套结构 JSON（struct.children / array.item）
    access_mode   varchar(8)   DEFAULT 'rw',         -- 读写模式 rw/r
    unit          varchar(32),                       -- 单位
    value_source  varchar(16)  NOT NULL,             -- 值来源
    calc_method   varchar(16),                       -- 计算方式（value_source=calc 时必填）
    calc_config   text,                              -- 计算配置 JSON
    sort          int4         DEFAULT 0
);
COMMENT ON TABLE  ss_iot_thing_property IS '物模型-属性';
COMMENT ON COLUMN ss_iot_thing_property.model_id     IS '物模型 ID';
COMMENT ON COLUMN ss_iot_thing_property.identifier   IS '属性标识符';
COMMENT ON COLUMN ss_iot_thing_property.data_type    IS '数据类型 double/int/string/bool/enum/struct/array';
COMMENT ON COLUMN ss_iot_thing_property.specs        IS '嵌套结构 JSON（struct/array 时）';
COMMENT ON COLUMN ss_iot_thing_property.access_mode  IS '读写模式 rw/r';
COMMENT ON COLUMN ss_iot_thing_property.value_source IS '值来源 device_upload/calc/system/manual';
COMMENT ON COLUMN ss_iot_thing_property.calc_method  IS '计算方式 java_bean/expression/sql/python/script';
COMMENT ON COLUMN ss_iot_thing_property.calc_config  IS '计算配置 JSON（按 calc_method）';
-- ===== 3) 事件表 =====
-- output_data：输出参数 JSON 数组（[{name,identifier,data_type}]）
CREATE TABLE IF NOT EXISTS ss_iot_thing_event (
    id            bigserial    PRIMARY KEY,
    model_id      int8         NOT NULL,
    identifier    varchar(64)  NOT NULL,
    name          varchar(128),
    event_type    varchar(16)  DEFAULT 'info',       -- 事件类型 info/alert/error
    output_data   text,                              -- 输出参数 JSON 数组
    description   varchar(500),
    sort          int4         DEFAULT 0
);
COMMENT ON TABLE  ss_iot_thing_event IS '物模型-事件';
COMMENT ON COLUMN ss_iot_thing_event.model_id    IS '物模型 ID';
COMMENT ON COLUMN ss_iot_thing_event.event_type  IS '事件类型 info/alert/error';
COMMENT ON COLUMN ss_iot_thing_event.output_data IS '输出参数 JSON 数组';
-- ===== 4) 服务表（_def 后缀避免与 Spring Service 层命名冲突）=====
-- input_data / output_data：输入/输出参数 JSON 数组
CREATE TABLE IF NOT EXISTS ss_iot_thing_service_def (
    id            bigserial    PRIMARY KEY,
    model_id      int8         NOT NULL,
    identifier    varchar(64)  NOT NULL,
    name          varchar(128),
    call_type     varchar(8)   DEFAULT 'async',      -- 调用方式 async/sync
    input_data    text,                              -- 输入参数 JSON 数组
    output_data   text,                              -- 输出参数 JSON 数组
    description   varchar(500),
    sort          int4         DEFAULT 0
);
COMMENT ON TABLE  ss_iot_thing_service_def IS '物模型-服务';
COMMENT ON COLUMN ss_iot_thing_service_def.model_id   IS '物模型 ID';
COMMENT ON COLUMN ss_iot_thing_service_def.call_type  IS '调用方式 async/sync';
COMMENT ON COLUMN ss_iot_thing_service_def.input_data IS '输入参数 JSON 数组';
COMMENT ON COLUMN ss_iot_thing_service_def.output_data IS '输出参数 JSON 数组';

-- ---------- 建表：ss_wechat.sql (26 条) ----------
-- ===== 微信公众号模块建表（从 weixin-admin 移植，bixww_ → ss_ 已完成，SQL Server → PostgreSQL）=====
-- 注意：原项目无建表 SQL，以下根据实体字段反推生成。

-- 1. 公众号账号配置
CREATE TABLE IF NOT EXISTS ss_wx_account (
    appid       varchar(64)  PRIMARY KEY,          -- 公众号AppID
    name        varchar(128) NOT NULL,             -- 公众号名称
    type        int4         DEFAULT 0,             -- 账号类型（0普通 1认证）
    verified    boolean      DEFAULT false,         -- 是否认证
    secret      varchar(128) NOT NULL,              -- AppSecret
    token       varchar(128),                       -- 消息校验Token
    aes_key     varchar(256)                        -- 消息加解密密钥
);
COMMENT ON TABLE ss_wx_account IS '微信公众号账号配置';
-- 2. 注册用户
CREATE TABLE IF NOT EXISTS ss_wx_user (
    openid          varchar(64)  PRIMARY KEY,
    name            varchar(128),
    created         timestamp,
    status          varchar(16),
    company         varchar(128),
    mobile          varchar(32),
    idcard          varchar(32),
    nickname        varchar(128),
    head_img_url    varchar(512),
    sex             varchar(8),
    country         varchar(64),
    province        varchar(64),
    city            varchar(64),
    appid           varchar(64),
    subscribe_time  int8,
    subscribe       boolean      DEFAULT false,
    unionid         varchar(64),
    remark          varchar(256),
    tag_ids         varchar(256),
    subscribe_scene varchar(64),
    qr_scene_str    varchar(128)
);
COMMENT ON TABLE ss_wx_user IS '微信公众号注册用户';
-- 3. 粉丝表（与 wx_user 类似，部分功能使用）
CREATE TABLE IF NOT EXISTS ss_wx_fans (
    openid          varchar(64)  PRIMARY KEY,
    appid           varchar(64),
    phone           varchar(32),
    nickname        varchar(128),
    sex             int4,
    city            varchar(64),
    province        varchar(64),
    head_img_url    varchar(512),
    subscribe_time  int8,
    subscribe       boolean      DEFAULT false,
    unionid         varchar(64),
    remark          varchar(256),
    tag_ids         varchar(256),
    subscribe_scene varchar(64),
    qr_scene_str    varchar(128)
);
COMMENT ON TABLE ss_wx_fans IS '微信公众号粉丝';
-- 4. 栏目（分类）
CREATE TABLE IF NOT EXISTS ss_category (
    id            varchar(64) PRIMARY KEY,
    category_name varchar(128)
);
COMMENT ON TABLE ss_category IS '文章栏目/分类';
-- 5. 文章
CREATE TABLE IF NOT EXISTS ss_article (
    id          varchar(64)  PRIMARY KEY,
    category_id varchar(64),
    title       varchar(256),
    source      varchar(128),
    descr       text,
    create_by   varchar(64),
    create_time varchar(32),
    update_by   varchar(64),
    update_time varchar(32),
    model_id    varchar(64)
);
COMMENT ON TABLE ss_article IS '公众号文章';
-- 6. 文章附件
CREATE TABLE IF NOT EXISTS ss_article_files (
    id          varchar(64) PRIMARY KEY,
    title       varchar(256),
    file_path   varchar(512),
    create_time varchar(32),
    type        varchar(32),
    article_id  varchar(64)
);
COMMENT ON TABLE ss_article_files IS '文章附件';
-- 7. 消息记录
CREATE TABLE IF NOT EXISTS ss_wx_msg (
    id          bigserial   PRIMARY KEY,
    appid       varchar(64),
    openid      varchar(64),
    in_out      int2,                         -- 0=接收 1=发送
    msg_type    varchar(32),
    detail      text,                          -- JSON
    create_time timestamp
);
COMMENT ON TABLE ss_wx_msg IS '微信消息记录';
-- 8. 自动回复规则
CREATE TABLE IF NOT EXISTS ss_wx_msg_reply_rule (
    rule_id          bigserial    PRIMARY KEY,
    appid            varchar(64),
    rule_name        varchar(128),
    match_value      varchar(256),
    exact_match      boolean      DEFAULT false,
    reply_type       varchar(32),
    reply_content    text,
    status           boolean      DEFAULT true,
    "desc"           varchar(256),
    effect_time_start time,
    effect_time_end   time,
    priority         int4         DEFAULT 0,
    update_time      timestamp
);
COMMENT ON TABLE ss_wx_msg_reply_rule IS '微信自动回复规则';
-- 9. 模板消息
CREATE TABLE IF NOT EXISTS ss_wx_msg_template (
    id          bigserial    PRIMARY KEY,
    appid       varchar(64),
    template_id varchar(128),
    name        varchar(128),
    title       varchar(256),
    content     text,
    data        text,                          -- JSON数组
    url         varchar(512),
    miniprogram text,                          -- JSON
    status      varchar(16),
    update_time timestamp
);
COMMENT ON TABLE ss_wx_msg_template IS '微信模板消息';
-- 10. 模板消息发送日志
CREATE TABLE IF NOT EXISTS ss_wx_template_msg_log (
    log_id      bigserial    PRIMARY KEY,
    appid       varchar(64),
    touser      varchar(64),
    template_id varchar(128),
    data        text,                          -- JSON数组
    url         varchar(512),
    miniprogram text,                          -- JSON
    send_time   timestamp,
    send_result varchar(256)
);
COMMENT ON TABLE ss_wx_template_msg_log IS '模板消息发送日志';
-- 11. 二维码
CREATE TABLE IF NOT EXISTS ss_wx_qr_code (
    id          bigserial    PRIMARY KEY,
    appid       varchar(64),
    is_temp     boolean,
    scene_str   varchar(256),
    ticket      varchar(512),
    url         varchar(512),
    expire_time timestamp,
    create_time timestamp
);
COMMENT ON TABLE ss_wx_qr_code IS '微信二维码';
-- 12. 用户-站点关联
CREATE TABLE IF NOT EXISTS SS_USERS_STATIONS (
    id      bigserial    PRIMARY KEY,
    user_id varchar(64),
    stcd    varchar(32),
    tm      timestamp,
    status  varchar(16)
);
COMMENT ON TABLE SS_USERS_STATIONS IS '微信用户-测站关联';
CREATE UNIQUE INDEX IF NOT EXISTS idx_ss_users_stations_user_stcd ON SS_USERS_STATIONS(user_id, stcd);
CREATE INDEX IF NOT EXISTS idx_ss_users_stations_stcd ON SS_USERS_STATIONS(stcd);

-- ---------- 建表：rbac_abac_init.sql (12 条) ----------
-- =============================================
-- RBAC + ABAC 权限架构 - PostgreSQL 建表脚本
-- =============================================

-- 站点属性直接使用水文标准库表 st_stbprp_b。

CREATE TABLE IF NOT EXISTS ss_sys_data_policy (
    id          VARCHAR(36) PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    expression  TEXT NOT NULL,
    priority    INTEGER DEFAULT 0,
    effect      VARCHAR(10) DEFAULT 'ALLOW',
    role_id     VARCHAR(36),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_policy_role ON ss_sys_data_policy(role_id);
CREATE INDEX IF NOT EXISTS idx_policy_effect ON ss_sys_data_policy(effect);
-- ABAC 条件求值列索引：避免上万测站时按属性筛选走全表扫描。
CREATE INDEX IF NOT EXISTS idx_st_stbprp_b_sttp ON st_stbprp_b(sttp);
CREATE INDEX IF NOT EXISTS idx_st_stbprp_b_addvcd ON st_stbprp_b(addvcd);
CREATE INDEX IF NOT EXISTS idx_st_stbprp_b_bsnm ON st_stbprp_b(bsnm);
CREATE INDEX IF NOT EXISTS idx_st_stbprp_b_rvnm ON st_stbprp_b(rvnm);
CREATE INDEX IF NOT EXISTS idx_st_stbprp_b_bscd ON st_stbprp_b(bscd);
-- ABAC 授权物化表：按角色组合持久化最终允许站点集合，查询走标准 EXISTS semi-join。
-- 与数据库专有语法无关（不使用数组/RLS/分区），任意关系型数据库均可建表。
CREATE TABLE IF NOT EXISTS ss_sys_abac_scope (
    scope_key VARCHAR(64) NOT NULL,
    stcd      VARCHAR(32) NOT NULL,
    PRIMARY KEY (scope_key, stcd)
);
CREATE INDEX IF NOT EXISTS idx_ss_sys_abac_scope_stcd ON ss_sys_abac_scope(stcd);
-- 已物化角色组合登记表：授权变更时按登记的 role_ids 增量重算，不做全量重建。
CREATE TABLE IF NOT EXISTS ss_sys_abac_scope_binding (
    scope_key   VARCHAR(64) PRIMARY KEY,
    role_ids    VARCHAR(1000) NOT NULL,
    policy_ver  VARCHAR(64),
    station_ver VARCHAR(64),
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_ss_sys_abac_scope_binding_role ON ss_sys_abac_scope_binding(role_ids);

-- ---------- 建表：sys_portal_config.sql (9 条) ----------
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

-- ---------- 建表：fcst_workflow_init.sql (25 条) ----------
-- 单站预报、率定与上下游演进。可重复执行，不修改现有水雨情业务表。
CREATE TABLE IF NOT EXISTS ss_fcst_rainfall_scenario (
    id BIGSERIAL PRIMARY KEY,
    stcd VARCHAR(32) NOT NULL,
    scenario_name VARCHAR(200) NOT NULL,
    source VARCHAR(32) NOT NULL DEFAULT 'SIMULATED',
    start_time TIMESTAMP NOT NULL,
    hours INTEGER NOT NULL,
    seed BIGINT NOT NULL DEFAULT 0,
    status VARCHAR(24) NOT NULL DEFAULT 'READY',
    created_by VARCHAR(64),
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_fcst_scenario_hours CHECK (hours BETWEEN 1 AND 720)
);
CREATE INDEX IF NOT EXISTS idx_fcst_scenario_stcd_time ON ss_fcst_rainfall_scenario(stcd, create_time DESC);
CREATE TABLE IF NOT EXISTS ss_fcst_rainfall_detail (
    id BIGSERIAL PRIMARY KEY,
    scenario_id BIGINT NOT NULL REFERENCES ss_fcst_rainfall_scenario(id) ON DELETE CASCADE,
    step INTEGER NOT NULL,
    tm TIMESTAMP NOT NULL,
    rainfall NUMERIC(12, 4) NOT NULL,
    CONSTRAINT uk_fcst_rainfall_step UNIQUE (scenario_id, step),
    CONSTRAINT ck_fcst_rainfall_nonnegative CHECK (rainfall >= 0)
);
CREATE TABLE IF NOT EXISTS ss_fcst_forecast_run (
    id BIGSERIAL PRIMARY KEY,
    model_key VARCHAR(32) NOT NULL,
    stcd VARCHAR(32) NOT NULL,
    upstream_stcd VARCHAR(32),
    scenario_id BIGINT REFERENCES ss_fcst_rainfall_scenario(id) ON DELETE SET NULL,
    calibration_id BIGINT,
    run_type VARCHAR(24) NOT NULL DEFAULT 'FORECAST',
    status VARCHAR(24) NOT NULL,
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP NOT NULL,
    request_json JSONB NOT NULL,
    result_json JSONB NOT NULL,
    summary_json JSONB NOT NULL,
    metrics_json JSONB,
    data_source VARCHAR(32),
    created_by VARCHAR(64),
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    error_message VARCHAR(2000)
);
CREATE INDEX IF NOT EXISTS idx_fcst_run_stcd_time ON ss_fcst_forecast_run(stcd, create_time DESC);
CREATE INDEX IF NOT EXISTS idx_fcst_run_model_time ON ss_fcst_forecast_run(model_key, create_time DESC);
CREATE TABLE IF NOT EXISTS ss_fcst_params_calibration_config (
    id BIGSERIAL PRIMARY KEY,
    scheme_name VARCHAR(200),
    model_id INTEGER,
    objects_id VARCHAR(64),
    fcstplan_id VARCHAR(64),
    result_score VARCHAR(64),
    start_time VARCHAR(64),
    end_time VARCHAR(64),
    status VARCHAR(24),
    create_time VARCHAR(64),
    update_time VARCHAR(64)
);
CREATE TABLE IF NOT EXISTS ss_fcst_params_calibration_detail (
    id BIGSERIAL PRIMARY KEY,
    calibration_id BIGINT,
    param_name VARCHAR(100),
    param_desc VARCHAR(500),
    param_value NUMERIC(20, 8),
    value_min NUMERIC(20, 8),
    value_max NUMERIC(20, 8),
    unit VARCHAR(32),
    param_category VARCHAR(64),
    is_fixed INTEGER DEFAULT 0,
    sort NUMERIC(10, 2),
    create_time VARCHAR(64),
    update_time VARCHAR(64)
);
ALTER TABLE ss_fcst_params_calibration_config ADD COLUMN IF NOT EXISTS model_key VARCHAR(32);
ALTER TABLE ss_fcst_params_calibration_config ADD COLUMN IF NOT EXISTS stcd VARCHAR(32);
ALTER TABLE ss_fcst_params_calibration_config ADD COLUMN IF NOT EXISTS upstream_stcd VARCHAR(32);
ALTER TABLE ss_fcst_params_calibration_config ADD COLUMN IF NOT EXISTS calibration_start TIMESTAMP;
ALTER TABLE ss_fcst_params_calibration_config ADD COLUMN IF NOT EXISTS calibration_end TIMESTAMP;
ALTER TABLE ss_fcst_params_calibration_config ADD COLUMN IF NOT EXISTS validation_start TIMESTAMP;
ALTER TABLE ss_fcst_params_calibration_config ADD COLUMN IF NOT EXISTS validation_end TIMESTAMP;
ALTER TABLE ss_fcst_params_calibration_config ADD COLUMN IF NOT EXISTS metrics_json JSONB;
ALTER TABLE ss_fcst_params_calibration_config ADD COLUMN IF NOT EXISTS convergence_json JSONB;
ALTER TABLE ss_fcst_params_calibration_config ADD COLUMN IF NOT EXISTS data_source VARCHAR(32);
ALTER TABLE ss_fcst_params_calibration_config ADD COLUMN IF NOT EXISTS error_message VARCHAR(2000);
ALTER TABLE ss_fcst_params_calibration_config ADD COLUMN IF NOT EXISTS run_id BIGINT;
ALTER TABLE ss_fcst_params_calibration_config ADD COLUMN IF NOT EXISTS lag_hours INTEGER;
ALTER TABLE ss_fcst_params_calibration_config ADD COLUMN IF NOT EXISTS coefficient_a NUMERIC(20, 8);
ALTER TABLE ss_fcst_params_calibration_config ADD COLUMN IF NOT EXISTS coefficient_b NUMERIC(20, 8);
CREATE TABLE IF NOT EXISTS ss_fcst_history_sample (
    stcd VARCHAR(32) NOT NULL,
    tm TIMESTAMP NOT NULL,
    rainfall NUMERIC(12, 4),
    evaporation NUMERIC(12, 4),
    q NUMERIC(14, 5),
    z NUMERIC(12, 4),
    source VARCHAR(32) NOT NULL DEFAULT 'SYNTHETIC_DEMO',
    PRIMARY KEY (stcd, tm)
);
CREATE INDEX IF NOT EXISTS idx_fcst_history_stcd_time ON ss_fcst_history_sample(stcd, tm);


-- ============================================================
-- 补全：代码中引用但原初始化脚本缺失的表（共 52 张）
-- 字段由 Java 实体类 / Mapper XML 反推，类型为合理映射。
-- 全部 CREATE TABLE IF NOT EXISTS，可重复执行。
-- ============================================================


-- bixww_gridset  [PK: id]
-- 实体: com.bixww.ss.model.SsGridset
CREATE TABLE IF NOT EXISTS bixww_gridset (
    created TIMESTAMP,
    data NUMERIC(18,4),
    id VARCHAR(255),
    lat NUMERIC(18,4),
    lon NUMERIC(18,4),
    range INTEGER,
    tm VARCHAR(255),
    top VARCHAR(255),
    PRIMARY KEY (id)
);

-- bixww_riverbasin_nc  [PK: id]
CREATE TABLE IF NOT EXISTS bixww_riverbasin_nc (
    created VARCHAR(255),
    data VARCHAR(255),
    id VARCHAR(64),
    iver_basin_id VARCHAR(64),
    lat VARCHAR(255),
    lon VARCHAR(255),
    nd_hour VARCHAR(255),
    range VARCHAR(255),
    start_hour VARCHAR(255),
    tm TIMESTAMP,
    PRIMARY KEY (id)
);

-- bixww_video_device  [PK: id]
-- 实体: com.bixww.video.ys.model.VideoDevice
CREATE TABLE IF NOT EXISTS bixww_video_device (
    access_type VARCHAR(255),
    addvcd VARCHAR(255),
    channel_no INTEGER,
    comments VARCHAR(255),
    id SERIAL,
    lgtd NUMERIC(18,4),
    lttd NUMERIC(18,4),
    office_name VARCHAR(255),
    play_address VARCHAR(255),
    river_id VARCHAR(255),
    rvnm VARCHAR(255),
    town VARCHAR(255),
    video_name VARCHAR(255),
    video_serial VARCHAR(255),
    videodevice VARCHAR(255),
    PRIMARY KEY (id)
);

-- bixww_video_device_stcd  [PK: video_device_id]
-- 实体: com.bixww.video.ys.model.VideoDeviceStcd
CREATE TABLE IF NOT EXISTS bixww_video_device_stcd (
    stcd VARCHAR(255),
    video_device_id SERIAL,
    PRIMARY KEY (video_device_id)
);

-- eis_sndt_rainforecast  [无主键候选]
CREATE TABLE IF NOT EXISTS eis_sndt_rainforecast (
    data VARCHAR(255),
    lat VARCHAR(255),
    lon VARCHAR(255),
    period VARCHAR(255),
    tm TIMESTAMP
);

-- gp_station  [PK: gp_id]
-- 实体: com.bixww.duty.model.GpStation
CREATE TABLE IF NOT EXISTS gp_station (
    f_cityid VARCHAR(255),
    f_countyid VARCHAR(255),
    f_createdate TIMESTAMP,
    f_createuserid VARCHAR(255),
    f_createusername VARCHAR(255),
    f_deletemark INTEGER,
    f_description VARCHAR(255),
    f_enabledmark INTEGER,
    f_modifydate TIMESTAMP,
    f_modifyuserid VARCHAR(255),
    f_modifyusername VARCHAR(255),
    f_provinceid VARCHAR(255),
    gp_bshuiwei NUMERIC(18,4),
    gp_chulidw VARCHAR(255),
    gp_clfazhi NUMERIC(18,4),
    gp_clxishu NUMERIC(18,4),
    gp_dztype VARCHAR(255),
    gp_fuzhedh VARCHAR(255),
    gp_fuzhedw VARCHAR(255),
    gp_gldanweri VARCHAR(255),
    gp_gldwlxdh VARCHAR(255),
    gp_gldwlxr VARCHAR(255),
    gp_id VARCHAR(255),
    gp_ispdjx INTEGER,
    gp_kaidudw VARCHAR(255),
    gp_kuronglv VARCHAR(255),
    gp_lat NUMERIC(18,4),
    gp_lianxirren VARCHAR(255),
    gp_log NUMERIC(18,4),
    gp_name VARCHAR(255),
    gp_namejp VARCHAR(255),
    gp_remarks VARCHAR(255),
    gp_rongliang NUMERIC(18,4),
    gp_skurong NUMERIC(18,4),
    gp_sort NUMERIC(18,4),
    gp_sshuiwei NUMERIC(18,4),
    gp_swcode VARCHAR(255),
    gp_swfazhi NUMERIC(18,4),
    gp_swrevise NUMERIC(18,4),
    gp_type VARCHAR(255),
    gp_wshuiwei NUMERIC(18,4),
    gp_wswrevise NUMERIC(18,4),
    gp_xyswrevise NUMERIC(18,4),
    gp_yujinsj INTEGER,
    gp_zhanma VARCHAR(255),
    gp_zkurong NUMERIC(18,4),
    gp_zmfazhi NUMERIC(18,4),
    gp_zshuiwei NUMERIC(18,4),
    PRIMARY KEY (gp_id)
);

-- gp_stationll  [无主键候选]
CREATE TABLE IF NOT EXISTS gp_stationll (
    gp_liuliang VARCHAR(255),
    gp_name VARCHAR(255),
    gp_stationid VARCHAR(255),
    gp_swcode VARCHAR(255),
    gp_syshuiwei VARCHAR(255),
    gp_time TIMESTAMP,
    ll VARCHAR(255),
    st VARCHAR(255)
);

-- ss_config_notify_rule  [PK: id]
-- 实体: com.bixww.notify.notifyRule.model.SsConfigNotifyRule
CREATE TABLE IF NOT EXISTS ss_config_notify_rule (
    description VARCHAR(255),
    end_time VARCHAR(255),
    escalation_minutes VARCHAR(255),
    id SERIAL,
    level VARCHAR(255),
    max_notify_count INTEGER,
    name VARCHAR(255),
    notify_method VARCHAR(255),
    personnel_tag_id VARCHAR(64),
    personnel_tag_name VARCHAR(255),
    rel VARCHAR(255),
    repeat_window_minutes INTEGER,
    rule_code VARCHAR(255),
    rule_name VARCHAR(255),
    rule_route_id INTEGER,
    start_time VARCHAR(255),
    status VARCHAR(255),
    target_type VARCHAR(255),
    PRIMARY KEY (id)
);

-- ss_config_warn  [PK: id]
-- 实体: com.bixww.threshold.model.SsConfigWarn
CREATE TABLE IF NOT EXISTS ss_config_warn (
    addvcd VARCHAR(255),
    create_time TIMESTAMP,
    duration INTEGER,
    id SERIAL,
    level INTEGER,
    notify_rule_id VARCHAR(64),
    notify_rule_name VARCHAR(255),
    notifyrule_id VARCHAR(64),
    remarks VARCHAR(255),
    repeat_interval INTEGER,
    repeatable INTEGER,
    rule_name VARCHAR(255),
    status INTEGER,
    stcd VARCHAR(255),
    stnm VARCHAR(255),
    threshold_max NUMERIC(18,4),
    threshold_min NUMERIC(18,4),
    trigger_condition VARCHAR(255),
    unit VARCHAR(255),
    update_time TIMESTAMP,
    warn_name VARCHAR(255),
    warn_type VARCHAR(255),
    PRIMARY KEY (id)
);

-- ss_dangerarea_info  [PK: stcd]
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

-- ss_dangerarea_warn  [PK: dangerarea_id]
-- 实体: com.bixww.ss.model.SsDangerareaWarn
CREATE TABLE IF NOT EXISTS ss_dangerarea_warn (
    dangerarea_id SERIAL,
    intv INTEGER,
    type VARCHAR(255),
    warn NUMERIC(18,4),
    PRIMARY KEY (dangerarea_id)
);

-- ss_duty_schedule  [PK: id]
-- 实体: com.bixww.notify.notifyRule.model.SsDutySchedule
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

-- ss_evaporation  [PK: stcd,tm]
CREATE TABLE IF NOT EXISTS ss_evaporation (
    stcd VARCHAR(255),
    tm TIMESTAMP,
    eptp VARCHAR(255),
    value NUMERIC(18,4),
    PRIMARY KEY (stcd, tm)
);

-- ss_fcst_p_r  [PK: id]
-- 实体: com.bixww.forecast.api.model.SsFcstPR
CREATE TABLE IF NOT EXISTS ss_fcst_p_r (
    id SERIAL,
    objects_id VARCHAR(255),
    objectsid VARCHAR(255),
    pa NUMERIC(18,4),
    PRIMARY KEY (id)
);

-- ss_fcst_peak_lag_time  [PK: id]
-- 实体: com.bixww.forecast.api.model.SsFcstPeakLagTime
CREATE TABLE IF NOT EXISTS ss_fcst_peak_lag_time (
    id SERIAL,
    lag_hours NUMERIC(18,4),
    objects_id VARCHAR(255),
    PRIMARY KEY (id)
);

-- ss_fcst_plan_rel_station  [PK: model_id,objects_id]
-- 实体: com.bixww.forecast.objects.model.SsFcstPlanRelStation
CREATE TABLE IF NOT EXISTS ss_fcst_plan_rel_station (
    lgtd VARCHAR(255),
    lttd VARCHAR(255),
    model_id INTEGER,
    objects_id VARCHAR(255),
    plan_id INTEGER,
    sfprs VARCHAR(255),
    stb VARCHAR(255),
    stcd VARCHAR(255),
    stnm VARCHAR(255),
    sttp VARCHAR(255),
    weight NUMERIC(18,4),
    PRIMARY KEY (model_id, objects_id)
);

-- ss_fcst_unit_hydrograph  [PK: id]
-- 实体: com.bixww.forecast.api.model.SsFcstUnitHydrograph
CREATE TABLE IF NOT EXISTS ss_fcst_unit_hydrograph (
    delta_t INTEGER,
    hydrograph_code VARCHAR(255),
    id SERIAL,
    objects_id VARCHAR(255),
    ordinate_value NUMERIC(18,4),
    source VARCHAR(255),
    step_no INTEGER,
    PRIMARY KEY (id)
);

-- ss_hexinzhouisland_info  [PK: id]
-- 实体: com.bixww.ss.model.SsHexinzhouislandInfo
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

-- ss_message_config  [PK: id]
-- 实体: com.bixww.ss.model.SsMessageConfig
CREATE TABLE IF NOT EXISTS ss_message_config (
    id SERIAL,
    msg_type VARCHAR(255),
    stcd VARCHAR(255),
    send_type VARCHAR(255),
    receipt_person VARCHAR(255),
    contact_way VARCHAR(255),
    inside VARCHAR(255),
    PRIMARY KEY (id)
);

-- ss_message_history  [PK: id]
-- 实体: com.bixww.ss.model.SsMessageHistory
CREATE TABLE IF NOT EXISTS ss_message_history (
    auto VARCHAR(255),
    comments VARCHAR(255),
    dis_id INTEGER,
    event_id BIGINT,
    event_type VARCHAR(255),
    id SERIAL,
    message VARCHAR(255),
    msg_group VARCHAR(255),
    msg_id VARCHAR(255),
    msg_info_phone VARCHAR(255),
    msg_info_type VARCHAR(255),
    msg_type VARCHAR(255),
    name VARCHAR(255),
    receipt_status VARCHAR(255),
    send_status VARCHAR(255),
    send_type VARCHAR(255),
    sms_tag VARCHAR(255),
    tm VARCHAR(255),
    warn_flow_id INTEGER,
    warn_type VARCHAR(255),
    PRIMARY KEY (id)
);

-- ss_message_person  [PK: id]
-- 实体: com.bixww.ss.model.SsMessagePerson
CREATE TABLE IF NOT EXISTS ss_message_person (
    department VARCHAR(255),
    duty VARCHAR(255),
    id SERIAL,
    name VARCHAR(255),
    phone VARCHAR(255),
    region_name VARCHAR(255),
    sex VARCHAR(255),
    tag_ids VARCHAR(255),
    tag_name VARCHAR(255),
    unit VARCHAR(255),
    PRIMARY KEY (id)
);

-- ss_meteo_api_source  [PK: id]
CREATE TABLE IF NOT EXISTS ss_meteo_api_source (
    bbox VARCHAR(255),
    cron_expr VARCHAR(255),
    enabled INTEGER,
    id VARCHAR(64),
    last_status VARCHAR(255),
    name VARCHAR(255),
    provider VARCHAR(255),
    token VARCHAR(255),
    PRIMARY KEY (id)
);

-- ss_meteo_nc_log  [无主键候选]
CREATE TABLE IF NOT EXISTS ss_meteo_nc_log (
    data_time TIMESTAMP,
    file_name VARCHAR(255),
    grid_count VARCHAR(255),
    message VARCHAR(255),
    status INTEGER
);

-- ss_meteo_nc_rule  [PK: id]
CREATE TABLE IF NOT EXISTS ss_meteo_nc_rule (
    base_path VARCHAR(255),
    crs VARCHAR(255),
    enabled INTEGER,
    file_regex VARCHAR(255),
    id VARCHAR(64),
    resample VARCHAR(255),
    sub_path VARCHAR(255),
    time_dim VARCHAR(255),
    var_name VARCHAR(255),
    PRIMARY KEY (id)
);

-- ss_pa_value  [PK: id]
-- 实体: com.bixww.forecast.pa.model.SsPaValue
CREATE TABLE IF NOT EXISTS ss_pa_value (
    calc_granularity VARCHAR(255),
    calc_time VARCHAR(255),
    create_time TIMESTAMP,
    decay_factor NUMERIC(18,4),
    id SERIAL,
    pa_value NUMERIC(18,4),
    partition_id INTEGER,
    period_days INTEGER,
    plan_id INTEGER,
    rainfall NUMERIC(18,4),
    source_type VARCHAR(255),
    stcd VARCHAR(255),
    stnm VARCHAR(255),
    total_rainfall NUMERIC(18,4),
    PRIMARY KEY (id)
);

-- ss_personnel_info  [PK: id]
-- 实体: com.bixww.notify.notifyRule.model.SsPersonnelInfo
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

-- ss_rel_configwarn_notifyrule  [无主键候选]
CREATE TABLE IF NOT EXISTS ss_rel_configwarn_notifyrule (
    type VARCHAR(255)
);

-- ss_rel_notifyrule_route  [PK: personnel_tag_id,rule_route_id]
CREATE TABLE IF NOT EXISTS ss_rel_notifyrule_route (
    description VARCHAR(255),
    end_time VARCHAR(255),
    escalation_minutes VARCHAR(255),
    level VARCHAR(255),
    max_notify_count INTEGER,
    notify_method VARCHAR(255),
    personnel_tag_id VARCHAR(64),
    personnel_tag_name VARCHAR(255),
    repeat_window_minutes INTEGER,
    rule_code VARCHAR(255),
    rule_name VARCHAR(255),
    rule_route_id INTEGER,
    start_time VARCHAR(255),
    status VARCHAR(255),
    target_type VARCHAR(255),
    PRIMARY KEY (personnel_tag_id, rule_route_id)
);

-- ss_rel_personnel_tag  [PK: personnel_id,tag_id]
-- 实体: com.bixww.notify.notifyRule.model.SsRelPersonnelTag
CREATE TABLE IF NOT EXISTS ss_rel_personnel_tag (
    personnel_id INTEGER,
    r2 VARCHAR(255),
    tag_id INTEGER,
    PRIMARY KEY (personnel_id, tag_id)
);

-- ss_station_push_config  [PK: id]
-- 实体: com.bixww.ss.model.SsStationPushConfig
CREATE TABLE IF NOT EXISTS ss_station_push_config (
    id BIGINT,
    phone VARCHAR(255),
    stcd VARCHAR(255),
    stnm VARCHAR(255),
    type VARCHAR(255),
    user_name VARCHAR(255),
    PRIMARY KEY (id)
);

-- ss_stats_water_day  [PK: stcd,tm]
-- 实体: com.bixww.stats.model.SsStatsWaterDay
CREATE TABLE IF NOT EXISTS ss_stats_water_day (
    avg_q NUMERIC(18,4),
    avg_z NUMERIC(18,4),
    avgq VARCHAR(255),
    avgz VARCHAR(255),
    max_z NUMERIC(18,4),
    maxz VARCHAR(255),
    min_z NUMERIC(18,4),
    minz VARCHAR(255),
    stcd VARCHAR(255),
    tm TIMESTAMP,
    PRIMARY KEY (stcd, tm)
);

-- ss_stcd_files  [PK: id]
-- 实体: com.bixww.ss.model.SsStcdFiles
CREATE TABLE IF NOT EXISTS ss_stcd_files (
    file_path VARCHAR(255),
    id SERIAL,
    ss VARCHAR(255),
    st VARCHAR(255),
    stcd VARCHAR(255),
    stnm VARCHAR(255),
    tm TIMESTAMP,
    PRIMARY KEY (id)
);

-- ss_sys_oauth_client_details  [PK: client_id]
CREATE TABLE IF NOT EXISTS ss_sys_oauth_client_details (
    client_id VARCHAR(255),
    client_secret VARCHAR(255),
    resource_ids VARCHAR(255),
    scope VARCHAR(255),
    authorized_grant_types VARCHAR(255),
    web_server_redirect_uri VARCHAR(255),
    authorities VARCHAR(255),
    access_token_validity INTEGER,
    refresh_token_validity INTEGER,
    additional_information VARCHAR(255),
    autoapprove VARCHAR(255),
    PRIMARY KEY (client_id)
);

-- ss_sys_office  [PK: id]
CREATE TABLE IF NOT EXISTS ss_sys_office (
    id VARCHAR(255),
    name VARCHAR(255),
    PRIMARY KEY (id)
);

-- ss_sys_roles_clients  [PK: client_id,role_id]
CREATE TABLE IF NOT EXISTS ss_sys_roles_clients (
    client_id VARCHAR(64),
    clientid VARCHAR(255),
    name VARCHAR(255),
    role_id VARCHAR(64),
    roleid VARCHAR(64),
    PRIMARY KEY (client_id, role_id)
);

-- ss_sys_roles_depts  [PK: id]
CREATE TABLE IF NOT EXISTS ss_sys_roles_depts (
    dept_id VARCHAR(64),
    id VARCHAR(64),
    ole_id VARCHAR(64),
    uuid VARCHAR(255),
    PRIMARY KEY (id)
);

-- ss_sys_roles_stations  [PK: role_id, stcd]
CREATE TABLE IF NOT EXISTS ss_sys_roles_stations (
    role_id VARCHAR(64),
    stcd VARCHAR(64),
    PRIMARY KEY (role_id, stcd)
);

-- ss_sys_users_stations  [PK: user_id]
CREATE TABLE IF NOT EXISTS ss_sys_users_stations (
    status INTEGER,
    user_id VARCHAR(64),
    PRIMARY KEY (user_id)
);

-- ss_tag  [PK: id]
-- 实体: com.bixww.notify.notifyRule.model.SsTag
CREATE TABLE IF NOT EXISTS ss_tag (
    id SERIAL,
    name VARCHAR(255),
    comments VARCHAR(255),
    system_flag BOOLEAN,
    description VARCHAR(255),
    level INTEGER,
    status VARCHAR(255),
    target_type VARCHAR(255),
    PRIMARY KEY (id)
);

-- ss_telemetry_message  [PK: stcd]
CREATE TABLE IF NOT EXISTS ss_telemetry_message (
    start_time TIMESTAMP,
    stcd VARCHAR(64),
    PRIMARY KEY (stcd)
);

-- ss_telemetry_station  [PK: stcd]
-- 实体: com.bixww.duty.model.SsTelemetryStation
CREATE TABLE IF NOT EXISTS ss_telemetry_station (
    stcd VARCHAR(255),
    stnm VARCHAR(255),
    PRIMARY KEY (stcd)
);

-- ss_video  [PK: stcd]
-- 实体: com.bixww.ss.model.SsVideo
CREATE TABLE IF NOT EXISTS ss_video (
    comments VARCHAR(255),
    index_code VARCHAR(255),
    name VARCHAR(255),
    parent_index_code VARCHAR(255),
    play_address VARCHAR(255),
    region_index_code VARCHAR(255),
    region_name VARCHAR(255),
    resource_type VARCHAR(255),
    stcd VARCHAR(64),
    stnm VARCHAR(255),
    vi VARCHAR(255),
    PRIMARY KEY (stcd)
);

-- ss_video_hierarchy  [PK: id]
-- 实体: com.bixww.video.ss.model.SsVideoHierarchy
CREATE TABLE IF NOT EXISTS ss_video_hierarchy (
    code VARCHAR(255),
    depth INTEGER,
    id BIGINT,
    is_leaf BOOLEAN,
    name VARCHAR(255),
    node_type VARCHAR(255),
    parent_id BIGINT,
    path VARCHAR(255),
    sort_no VARCHAR(255),
    PRIMARY KEY (id)
);

-- ss_video_stcd  [PK: stcd]
-- 实体: com.bixww.ss.model.SsVideoStcd
CREATE TABLE IF NOT EXISTS ss_video_stcd (
    index_code VARCHAR(255),
    stcd VARCHAR(255),
    stnm VARCHAR(255),
    PRIMARY KEY (stcd)
);

-- ss_voltage  [PK: stcd,tm]
CREATE TABLE IF NOT EXISTS ss_voltage (
    stcd VARCHAR(64),
    tm TIMESTAMP,
    type VARCHAR(255),
    voltage VARCHAR(255),
    PRIMARY KEY (stcd, tm)
);

-- ss_warn_log  [PK: id]
-- 实体: com.bixww.duty.model.SsWarnLog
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

-- st_soil_r  [PK: stcd,tm]
-- 实体: com.bixww.sl.model.StSoilR
CREATE TABLE IF NOT EXISTS st_soil_r (
    crpgrwprd VARCHAR(255),
    crpty VARCHAR(255),
    exkey VARCHAR(255),
    hitrsn VARCHAR(255),
    slm10 NUMERIC(18,4),
    slm100 NUMERIC(18,4),
    slm20 NUMERIC(18,4),
    slm30 NUMERIC(18,4),
    slm40 NUMERIC(18,4),
    slm60 NUMERIC(18,4),
    slm80 NUMERIC(18,4),
    slmmmt VARCHAR(255),
    srlslm NUMERIC(18,4),
    stcd VARCHAR(255),
    tm TIMESTAMP,
    vtavslm NUMERIC(18,4),
    PRIMARY KEY (stcd, tm)
);

-- sys_log  [PK: id]
-- 实体: com.bixww.auth.sys.model.SysLog
CREATE TABLE IF NOT EXISTS sys_log (
    agent VARCHAR(255),
    all_request VARCHAR(255),
    browser_name VARCHAR(255),
    id VARCHAR(255),
    ip VARCHAR(255),
    menu_id VARCHAR(255),
    menu_name VARCHAR(255),
    params VARCHAR(255),
    system_name VARCHAR(255),
    tm TIMESTAMP,
    type VARCHAR(255),
    uri VARCHAR(255),
    user_id VARCHAR(255),
    user_name VARCHAR(255),
    PRIMARY KEY (id)
);

-- sys_roles_depts  [PK: id]
-- 实体: com.bixww.auth.sys.model.SysRolesDepts
CREATE TABLE IF NOT EXISTS sys_roles_depts (
    dept_id VARCHAR(255),
    id VARCHAR(255),
    role_id VARCHAR(255),
    PRIMARY KEY (id)
);

-- sys_roles_menus  [PK: id]
-- 实体: com.bixww.auth.sys.model.SysRolesMenus
CREATE TABLE IF NOT EXISTS sys_roles_menus (
    id VARCHAR(255),
    menu_id VARCHAR(255),
    role_id VARCHAR(255),
    PRIMARY KEY (id)
);

-- sys_users_depts  [PK: id]
-- 实体: com.bixww.auth.sys.model.SysUsersDepts
CREATE TABLE IF NOT EXISTS sys_users_depts (
    dept_id VARCHAR(255),
    id VARCHAR(255),
    user_id VARCHAR(255),
    PRIMARY KEY (id)
);

-- sys_users_roles  [PK: id]
-- 实体: com.bixww.auth.sys.model.SysUsersRoles
CREATE TABLE IF NOT EXISTS sys_users_roles (
    id VARCHAR(255),
    role_id VARCHAR(255),
    user_id VARCHAR(255),
    PRIMARY KEY (id)
);

-- hydrolink 通用图层 / 预报模拟 / 值班交接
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
