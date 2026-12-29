-- =====================================================================
-- Patch: create tables / columns referenced by water-platform entities
-- but absent from schema.sql, and fix column type mismatches.
-- Safe to re-run (idempotent).
-- Apply: docker exec -i water-platform-postgres psql -U water -d water_demo -v ON_ERROR_STOP=1 < schema_missing_tables.sql
-- =====================================================================

BEGIN;

-- ---------------------------------------------------------------------
-- 1. Missing tables (from @TableName / MyBatis-Plus entities)
-- ---------------------------------------------------------------------

-- 值班管理
CREATE SEQUENCE IF NOT EXISTS ss_duty_user_id_seq;
CREATE TABLE IF NOT EXISTS ss_duty_user (
    id          varchar(64) PRIMARY KEY DEFAULT (nextval('ss_duty_user_id_seq')::text),
    full_name   varchar(100),
    tel         varchar(50),
    addvcd      varchar(50),
    addvnm      varchar(100),
    type        varchar(50),
    comments    varchar(500),
    duty_date   varchar(50),
    dept_name   varchar(100),
    grade       varchar(50),
    address     varchar(255)
);

-- 备品备件
CREATE TABLE IF NOT EXISTS ss_spareparts_info (
    id          varchar(64) PRIMARY KEY,
    name        varchar(100),
    type        varchar(50),
    num         double precision,
    unit        varchar(50),
    status      varchar(50),
    comments    varchar(500)
);

-- 应急预案
CREATE TABLE IF NOT EXISTS ss_emergency_plan (
    id                      serial PRIMARY KEY,
    stnm                    varchar(100),
    area                    varchar(100),
    addvcd                  varchar(50),
    organization_unit       varchar(200),
    examine_department      varchar(200),
    examine_reference       varchar(500),
    examine_date            timestamp,
    issue_date              timestamp,
    valid_date              timestamp,
    emergency_plan_url      varchar(500),
    approval_document_url   varchar(500)
);

-- 水库扩展信息
CREATE TABLE IF NOT EXISTS ss_reservoir (
    stcd                varchar(50) PRIMARY KEY,
    stnm                varchar(100),
    runoff_coefficient  double precision,
    remark              varchar(500)
);

-- 日蒸发量
CREATE TABLE IF NOT EXISTS st_dayev_r (
    stcd        varchar(50) NOT NULL,
    tm          timestamp   NOT NULL,
    eptp        varchar(50),
    dye         double precision,
    PRIMARY KEY (stcd, tm)
);

-- 蒸发量统计
CREATE TABLE IF NOT EXISTS st_estat_r (
    stcd        varchar(50) NOT NULL,
    idtm        timestamp   NOT NULL,
    sttdrcd     varchar(50),
    acce        double precision,
    PRIMARY KEY (stcd, idtm)
);

-- 土壤墒情特征值
CREATE TABLE IF NOT EXISTS st_soilch_b (
    stcd        varchar(50) PRIMARY KEY,
    sltp        varchar(50),
    sltx        varchar(50),
    sfbr        varchar(50),
    sspg        double precision,
    dsd         double precision,
    spor        double precision,
    shwc        double precision,
    fdcp        double precision,
    wlcp        double precision,
    comments    varchar(500),
    moditime    timestamp
);

-- 流量计算：规则动作 / 推理流配置
CREATE TABLE IF NOT EXISTS ss_rule_act (
    id          varchar(64) PRIMARY KEY,
    stcd        varchar(50),
    stnm        varchar(100),
    pid         varchar(64),
    type        varchar(50),
    opt         varchar(50),
    trigger_id  varchar(64),
    priority    integer
);

CREATE TABLE IF NOT EXISTS ss_inferflow_config (
    id          varchar(64) PRIMARY KEY,
    stcd        varchar(50),
    stnm        varchar(100),
    pid         varchar(64),
    type        varchar(50)
);

-- 操作日志（实体 @TableName("ss_sys_log")，与已有 sys_log 列结构一致）
CREATE TABLE IF NOT EXISTS ss_sys_log (
    id              varchar(64) PRIMARY KEY,
    menu_id         varchar(64),
    menu_name       varchar(200),
    type            varchar(50),
    user_id         varchar(64),
    user_name       varchar(100),
    tm              timestamp,
    params          varchar(2000),
    agent           varchar(500),
    all_request     varchar(2000),
    ip              varchar(64),
    uri             varchar(500),
    browser_name    varchar(100),
    system_name     varchar(100)
);

-- ---------------------------------------------------------------------
-- 2. Missing columns on existing hydrology tables
-- ---------------------------------------------------------------------

-- 河道站防洪指标
ALTER TABLE st_rvfcch_b ADD COLUMN IF NOT EXISTS ldkel      numeric;
ALTER TABLE st_rvfcch_b ADD COLUMN IF NOT EXISTS rdkel      numeric;
ALTER TABLE st_rvfcch_b ADD COLUMN IF NOT EXISTS wrq        numeric;
ALTER TABLE st_rvfcch_b ADD COLUMN IF NOT EXISTS flpq       numeric;
ALTER TABLE st_rvfcch_b ADD COLUMN IF NOT EXISTS obhtz      numeric;
ALTER TABLE st_rvfcch_b ADD COLUMN IF NOT EXISTS obhtztm    timestamp;
ALTER TABLE st_rvfcch_b ADD COLUMN IF NOT EXISTS ivhz       numeric;
ALTER TABLE st_rvfcch_b ADD COLUMN IF NOT EXISTS ivhztm     timestamp;
ALTER TABLE st_rvfcch_b ADD COLUMN IF NOT EXISTS obmxq      numeric;
ALTER TABLE st_rvfcch_b ADD COLUMN IF NOT EXISTS obmxqtm    timestamp;
ALTER TABLE st_rvfcch_b ADD COLUMN IF NOT EXISTS ivmxq      numeric;
ALTER TABLE st_rvfcch_b ADD COLUMN IF NOT EXISTS ivmxqtm    timestamp;
ALTER TABLE st_rvfcch_b ADD COLUMN IF NOT EXISTS hmxs       numeric;
ALTER TABLE st_rvfcch_b ADD COLUMN IF NOT EXISTS hmxstm     timestamp;
ALTER TABLE st_rvfcch_b ADD COLUMN IF NOT EXISTS hmxavv     numeric;
ALTER TABLE st_rvfcch_b ADD COLUMN IF NOT EXISTS hmxavvtm   timestamp;
ALTER TABLE st_rvfcch_b ADD COLUMN IF NOT EXISTS hlz        numeric;
ALTER TABLE st_rvfcch_b ADD COLUMN IF NOT EXISTS hlztm      timestamp;
ALTER TABLE st_rvfcch_b ADD COLUMN IF NOT EXISTS hmnq       numeric;
ALTER TABLE st_rvfcch_b ADD COLUMN IF NOT EXISTS hmnqtm     timestamp;
ALTER TABLE st_rvfcch_b ADD COLUMN IF NOT EXISTS taz        numeric;
ALTER TABLE st_rvfcch_b ADD COLUMN IF NOT EXISTS taq        numeric;
ALTER TABLE st_rvfcch_b ADD COLUMN IF NOT EXISTS laz        numeric;
ALTER TABLE st_rvfcch_b ADD COLUMN IF NOT EXISTS laq        numeric;
ALTER TABLE st_rvfcch_b ADD COLUMN IF NOT EXISTS sfz        numeric;
ALTER TABLE st_rvfcch_b ADD COLUMN IF NOT EXISTS sfq        numeric;
ALTER TABLE st_rvfcch_b ADD COLUMN IF NOT EXISTS moditime   timestamp;

-- 库(湖)站防洪指标
ALTER TABLE st_rsvrfcch_b ADD COLUMN IF NOT EXISTS damel      numeric;
ALTER TABLE st_rsvrfcch_b ADD COLUMN IF NOT EXISTS ddz        numeric;
ALTER TABLE st_rsvrfcch_b ADD COLUMN IF NOT EXISTS actz       numeric;
ALTER TABLE st_rsvrfcch_b ADD COLUMN IF NOT EXISTS ttcp       numeric;
ALTER TABLE st_rsvrfcch_b ADD COLUMN IF NOT EXISTS actcp      numeric;
ALTER TABLE st_rsvrfcch_b ADD COLUMN IF NOT EXISTS ddcp       numeric;
ALTER TABLE st_rsvrfcch_b ADD COLUMN IF NOT EXISTS hhrz       numeric;
ALTER TABLE st_rsvrfcch_b ADD COLUMN IF NOT EXISTS hmxw       numeric;
ALTER TABLE st_rsvrfcch_b ADD COLUMN IF NOT EXISTS hhrztm     timestamp;
ALTER TABLE st_rsvrfcch_b ADD COLUMN IF NOT EXISTS hmxinq     numeric;
ALTER TABLE st_rsvrfcch_b ADD COLUMN IF NOT EXISTS rstdr      numeric;
ALTER TABLE st_rsvrfcch_b ADD COLUMN IF NOT EXISTS hmxinqtm   timestamp;
ALTER TABLE st_rsvrfcch_b ADD COLUMN IF NOT EXISTS hmxotq     numeric;
ALTER TABLE st_rsvrfcch_b ADD COLUMN IF NOT EXISTS hmxotqtm   timestamp;
ALTER TABLE st_rsvrfcch_b ADD COLUMN IF NOT EXISTS hlrz       numeric;
ALTER TABLE st_rsvrfcch_b ADD COLUMN IF NOT EXISTS hlrztm     timestamp;
ALTER TABLE st_rsvrfcch_b ADD COLUMN IF NOT EXISTS hmninq     numeric;
ALTER TABLE st_rsvrfcch_b ADD COLUMN IF NOT EXISTS hmninqtm   timestamp;
ALTER TABLE st_rsvrfcch_b ADD COLUMN IF NOT EXISTS laz        numeric;
ALTER TABLE st_rsvrfcch_b ADD COLUMN IF NOT EXISTS sfq        numeric;
ALTER TABLE st_rsvrfcch_b ADD COLUMN IF NOT EXISTS moditime   timestamp;

-- 库(湖)站汛限水位
ALTER TABLE st_rsvrfsr_b ADD COLUMN IF NOT EXISTS bgmd      varchar(50);
ALTER TABLE st_rsvrfsr_b ADD COLUMN IF NOT EXISTS edmd      varchar(50);
ALTER TABLE st_rsvrfsr_b ADD COLUMN IF NOT EXISTS fstp      varchar(50);
ALTER TABLE st_rsvrfsr_b ADD COLUMN IF NOT EXISTS moditime  timestamp;

-- 测站基本属性（ABAC 流域编码 bscd 等）
ALTER TABLE st_stbprp_b ADD COLUMN IF NOT EXISTS bscd      varchar(50);
ALTER TABLE st_stbprp_b ADD COLUMN IF NOT EXISTS dtmnm     varchar(100);
ALTER TABLE st_stbprp_b ADD COLUMN IF NOT EXISTS dtmel     numeric;
ALTER TABLE st_stbprp_b ADD COLUMN IF NOT EXISTS dtpr      numeric;
ALTER TABLE st_stbprp_b ADD COLUMN IF NOT EXISTS frgrd     varchar(50);
ALTER TABLE st_stbprp_b ADD COLUMN IF NOT EXISTS esstym    varchar(20);
ALTER TABLE st_stbprp_b ADD COLUMN IF NOT EXISTS bgfrym    varchar(20);
ALTER TABLE st_stbprp_b ADD COLUMN IF NOT EXISTS atcunit   varchar(100);
ALTER TABLE st_stbprp_b ADD COLUMN IF NOT EXISTS admauth   varchar(100);
ALTER TABLE st_stbprp_b ADD COLUMN IF NOT EXISTS locality  varchar(100);
ALTER TABLE st_stbprp_b ADD COLUMN IF NOT EXISTS stbk      varchar(50);
ALTER TABLE st_stbprp_b ADD COLUMN IF NOT EXISTS stazt     integer;
ALTER TABLE st_stbprp_b ADD COLUMN IF NOT EXISTS dstrvm    numeric;
ALTER TABLE st_stbprp_b ADD COLUMN IF NOT EXISTS drna      integer;
ALTER TABLE st_stbprp_b ADD COLUMN IF NOT EXISTS usfl      varchar(50);
ALTER TABLE st_stbprp_b ADD COLUMN IF NOT EXISTS moditime  timestamp;

-- ---------------------------------------------------------------------
-- 3. Type fixes
-- ---------------------------------------------------------------------

-- 山洪危险区：实体 SsDangerAreaInfo.id 为 Integer(@TableId AUTO)，
-- SsDangerareaWarn.dangerareaId 为 Integer，原表 id 为 varchar 且主键在 stcd 上。
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = 'public' AND table_name = 'ss_dangerarea_info'
          AND column_name = 'id' AND data_type = 'character varying'
    ) THEN
        ALTER TABLE ss_dangerarea_info DROP CONSTRAINT IF EXISTS ss_dangerarea_info_pkey;
        ALTER TABLE ss_dangerarea_info DROP COLUMN id;
        ALTER TABLE ss_dangerarea_info ADD COLUMN id serial;
        ALTER TABLE ss_dangerarea_info ADD PRIMARY KEY (id);
        IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'ss_dangerarea_info_stcd_key') THEN
            ALTER TABLE ss_dangerarea_info ADD CONSTRAINT ss_dangerarea_info_stcd_key UNIQUE (stcd);
        END IF;
    END IF;
END $$;

DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = 'public' AND table_name = 'ss_dangerarea_info'
          AND column_name = 'lgtd' AND data_type = 'character varying'
    ) THEN
        ALTER TABLE ss_dangerarea_info ALTER COLUMN lgtd TYPE double precision USING lgtd::double precision;
        ALTER TABLE ss_dangerarea_info ALTER COLUMN lttd TYPE double precision USING lttd::double precision;
    END IF;
END $$;

COMMIT;
