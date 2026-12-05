-- =============================================
-- ABAC / 测站权限性能与正确性迁移脚本（PostgreSQL）
-- 仅在已有库上执行一次；新库可直接使用 postgres_demo_init.sql / rbac_abac_init.sql。
-- =============================================

-- basin_code 语义修正：新增真实流域编码列；历史数据如无编码可保持 NULL，
-- 求值器会同时匹配 bscd 与 bsnm，保证旧策略平滑过渡。
ALTER TABLE st_stbprp_b ADD COLUMN IF NOT EXISTS bscd VARCHAR(32);

-- 属性条件求值索引：上万测站时避免全表扫描。
CREATE INDEX IF NOT EXISTS idx_st_stbprp_b_sttp ON st_stbprp_b(sttp);
CREATE INDEX IF NOT EXISTS idx_st_stbprp_b_addvcd ON st_stbprp_b(addvcd);
CREATE INDEX IF NOT EXISTS idx_st_stbprp_b_bsnm ON st_stbprp_b(bsnm);
CREATE INDEX IF NOT EXISTS idx_st_stbprp_b_rvnm ON st_stbprp_b(rvnm);
CREATE INDEX IF NOT EXISTS idx_st_stbprp_b_bscd ON st_stbprp_b(bscd);

-- 用户-测站关联去重后建立唯一约束，支撑幂等批量写入与 semi-join 下推。
DELETE FROM ss_users_stations a
USING ss_users_stations b
WHERE a.user_id = b.user_id AND a.stcd = b.stcd AND a.id > b.id;
CREATE UNIQUE INDEX IF NOT EXISTS idx_ss_users_stations_user_stcd
    ON ss_users_stations(user_id, stcd);
CREATE INDEX IF NOT EXISTS idx_ss_users_stations_stcd ON ss_users_stations(stcd);

-- ABAC 授权物化表：角色组合 → 最终允许站点集合，查询走标准 EXISTS semi-join。
-- 通用方案：不依赖数组/RLS/分区，任意关系型数据库均可使用。
CREATE TABLE IF NOT EXISTS ss_sys_abac_scope (
    scope_key VARCHAR(64) NOT NULL,
    stcd      VARCHAR(32) NOT NULL,
    PRIMARY KEY (scope_key, stcd)
);
CREATE INDEX IF NOT EXISTS idx_ss_sys_abac_scope_stcd ON ss_sys_abac_scope(stcd);

-- 已物化角色组合登记表：授权变更时按登记的 role_ids 增量重算，避免全量重建。
CREATE TABLE IF NOT EXISTS ss_sys_abac_scope_binding (
    scope_key   VARCHAR(64) PRIMARY KEY,
    role_ids    VARCHAR(1000) NOT NULL,
    policy_ver  VARCHAR(64),
    station_ver VARCHAR(64),
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_ss_sys_abac_scope_binding_role ON ss_sys_abac_scope_binding(role_ids);

-- 从旧 TTL 缓存表迁移已物化数据；scope_key 算法保持不变，历史数据可直接复用。
INSERT INTO ss_sys_abac_scope (scope_key, stcd)
SELECT scope_key, stcd FROM ss_abac_scope_entry
ON CONFLICT DO NOTHING;

-- 旧表不再使用，确认迁移无误后可手动DROP；此处保留以兼容回滚。
-- DROP TABLE IF EXISTS ss_abac_scope_entry;
