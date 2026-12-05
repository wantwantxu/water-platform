-- =============================================================
-- ABAC 压测数据准备脚本（PostgreSQL）
-- 规模：100,000 测站 / 1,000 用户 / 1,000 角色组合 / 1,000 个物化作用域
--
-- 前置条件：已执行过 ABAC 建表脚本（rbac_abac_init.sql 或
--           abac_performance_migration.sql），即 ss_sys_abac_scope、
--           ss_sys_abac_scope_binding、st_stbprp_b 等表已存在。
--
-- 作用域大小分三档，用于分别观察不同授权范围的查询开销：
--   小：900 个作用域 × 1,000 站  = 900,000 行
--   中： 90 个作用域 × 10,000 站 = 900,000 行
--   大： 10 个作用域 × 100,000 站 = 1,000,000 行（全量站）
--   物化表合计约 280 万行，与生产上"大范围授权"最坏情况相当。
--
-- 所有压测数据使用专用前缀（站号 BCH、用户 bench_user_、角色 bench_role_），
-- 脚本开头先清理旧压测数据，可安全重复执行，不触碰业务数据。
--
-- 运行：psql -h <host> -U <user> -d <db> -v ON_ERROR_STOP=1 -f abac_bench_seed.sql
-- =============================================================

\set ON_ERROR_STOP on

-- -------------------------------------------------------------
-- 1. 清理旧压测数据（先删引用，再删主体）
-- -------------------------------------------------------------
DELETE FROM ss_sys_abac_scope AS s
USING ss_sys_abac_scope_binding AS b
WHERE s.scope_key = b.scope_key
  AND b.role_ids LIKE 'bench_role_%';

DELETE FROM ss_sys_abac_scope_binding WHERE role_ids LIKE 'bench_role_%';
DELETE FROM ss_sys_users_roles WHERE user_id LIKE 'bench_user_%';
DELETE FROM ss_sys_role       WHERE id LIKE 'bench_role_%';
DELETE FROM ss_sys_user       WHERE username LIKE 'bench_user_%';
DELETE FROM st_stbprp_b       WHERE stcd LIKE 'BCH%' AND length(stcd) = 9;

-- -------------------------------------------------------------
-- 2. 生成 100,000 个测站
-- -------------------------------------------------------------
INSERT INTO st_stbprp_b (stcd, stnm, sttp, bsnm, bscd, addvcd, rvnm, lgtd, lttd)
SELECT 'BCH' || lpad(t::text, 6, '0'),
       '压测站' || t,
       CASE WHEN t % 3 = 0 THEN 'HH' ELSE 'ZZ' END,
       '压测流域' || (t % 10),
       'BCHBASE' || lpad((t % 10)::text, 2, '0'),
       lpad((t % 100)::text, 6, '0'),
       '压测河' || (t % 20),
       110.0 + (t % 1000) / 10000.0,
       30.0  + (t % 1000) / 10000.0
FROM generate_series(1, 100000) AS t;

-- -------------------------------------------------------------
-- 3. 生成 1,000 个角色 / 用户，并一一关联
--    scope_key 与求值器一致：md5(join(sorted(distinct(roleIds)), ','))
--    这里每个用户仅一个角色，故 key = md5('bench_role_XXXX')
-- -------------------------------------------------------------
INSERT INTO ss_sys_role (id, name, description, data_scope, create_date)
SELECT 'bench_role_' || lpad(s::text, 4, '0'),
       '压测角色' || s,
       'ABAC 压测专用角色',
       'CUSTOM',
       CURRENT_TIMESTAMP
FROM generate_series(1, 1000) AS s;

INSERT INTO ss_sys_user (id, username, status, password, create_time, name)
SELECT 'bench_user_' || lpad(s::text, 4, '0'),
       'bench_user_' || lpad(s::text, 4, '0'),
       1,
       'bench-only-no-login',
       CURRENT_TIMESTAMP,
       '压测用户' || s
FROM generate_series(1, 1000) AS s;

INSERT INTO ss_sys_users_roles (id, user_id, role_id)
SELECT 'bench_ur_' || lpad(s::text, 4, '0'),
       'bench_user_' || lpad(s::text, 4, '0'),
       'bench_role_' || lpad(s::text, 4, '0')
FROM generate_series(1, 1000) AS s;

-- -------------------------------------------------------------
-- 4. 物化作用域：三档授权范围
--    步长 137 使各作用域站点区间错开，更接近真实用户分布。
-- -------------------------------------------------------------
-- 4a. 小范围：900 个角色 × 1,000 站
INSERT INTO ss_sys_abac_scope (scope_key, stcd)
SELECT md5('bench_role_' || lpad(s::text, 4, '0')),
       'BCH' || lpad((((s - 1) * 137 + (j - 1)) % 100000 + 1)::text, 6, '0')
FROM generate_series(1, 900) AS s
CROSS JOIN generate_series(1, 1000) AS j;

-- 4b. 中范围：90 个角色 × 10,000 站
INSERT INTO ss_sys_abac_scope (scope_key, stcd)
SELECT md5('bench_role_' || lpad(s::text, 4, '0')),
       'BCH' || lpad((((s - 901) * 137 + (j - 1)) % 100000 + 1)::text, 6, '0')
FROM generate_series(901, 990) AS s
CROSS JOIN generate_series(1, 10000) AS j;

-- 4c. 大范围：10 个角色 × 100,000 站（全量）
INSERT INTO ss_sys_abac_scope (scope_key, stcd)
SELECT md5('bench_role_' || lpad(s::text, 4, '0')),
       'BCH' || lpad(t::text, 6, '0')
FROM generate_series(991, 1000) AS s
CROSS JOIN generate_series(1, 100000) AS t;

-- -------------------------------------------------------------
-- 5. 登记表：让求值器认定物化数据为最新版本，避免压测时触发重建
-- -------------------------------------------------------------
INSERT INTO ss_sys_abac_scope_binding
    (scope_key, role_ids, policy_ver, station_ver, update_time)
SELECT md5('bench_role_' || lpad(s::text, 4, '0')),
       'bench_role_' || lpad(s::text, 4, '0'),
       'bench-v1',
       'bench-v1',
       CURRENT_TIMESTAMP
FROM generate_series(1, 1000) AS s
ON CONFLICT (scope_key) DO UPDATE SET
    role_ids    = EXCLUDED.role_ids,
    policy_ver  = EXCLUDED.policy_ver,
    station_ver = EXCLUDED.station_ver,
    update_time = CURRENT_TIMESTAMP;

-- -------------------------------------------------------------
-- 6. 更新统计信息，确保执行计划选择索引而非全表扫描
-- -------------------------------------------------------------
ANALYZE st_stbprp_b;
ANALYZE ss_sys_abac_scope;
ANALYZE ss_sys_abac_scope_binding;
ANALYZE ss_sys_users_roles;

-- -------------------------------------------------------------
-- 7. 输出数据规模确认
-- -------------------------------------------------------------
SELECT 'st_stbprp_b(压测站)' AS item, count(*) AS rows
FROM st_stbprp_b WHERE stcd LIKE 'BCH%' AND length(stcd) = 9
UNION ALL
SELECT 'ss_sys_abac_scope_binding(作用域)', count(*)
FROM ss_sys_abac_scope_binding WHERE role_ids LIKE 'bench_role_%'
UNION ALL
SELECT 'ss_sys_abac_scope(物化行数)', count(*)
FROM ss_sys_abac_scope AS s
JOIN ss_sys_abac_scope_binding AS b ON b.scope_key = s.scope_key
WHERE b.role_ids LIKE 'bench_role_%';
