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
