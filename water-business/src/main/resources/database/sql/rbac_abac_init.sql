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
