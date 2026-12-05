-- =============================================================
-- ABAC 压测数据清理脚本（PostgreSQL）
-- 只删除压测专用前缀的数据，不触碰业务数据。
-- 注意：abac_bench_seed.sql 开头已包含同样的清理逻辑，
--       本脚本仅供压测结束后单独清理使用。
-- 运行：psql -h <host> -U <user> -d <db> -v ON_ERROR_STOP=1 -f abac_bench_cleanup.sql
-- =============================================================

\set ON_ERROR_STOP on

DELETE FROM ss_sys_abac_scope AS s
USING ss_sys_abac_scope_binding AS b
WHERE s.scope_key = b.scope_key
  AND b.role_ids LIKE 'bench_role_%';

DELETE FROM ss_sys_abac_scope_binding WHERE role_ids LIKE 'bench_role_%';
DELETE FROM ss_sys_users_roles WHERE user_id LIKE 'bench_user_%';
DELETE FROM ss_sys_role       WHERE id LIKE 'bench_role_%';
DELETE FROM ss_sys_user       WHERE username LIKE 'bench_user_%';
DELETE FROM st_stbprp_b       WHERE stcd LIKE 'BCH%' AND length(stcd) = 9;

ANALYZE st_stbprp_b;
ANALYZE ss_sys_abac_scope;
ANALYZE ss_sys_abac_scope_binding;
ANALYZE ss_sys_users_roles;
