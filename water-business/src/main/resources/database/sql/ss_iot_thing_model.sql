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

-- 菜单与按钮权限由 postgres_demo_init.sql 统一维护，避免不同初始化入口产生重复菜单。
