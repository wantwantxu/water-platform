-- =============================================
-- RBAC + ABAC 权限架构 - 建表脚本
-- =============================================

-- 1. 站点属性表（ABAC 核心属性源）
-- 直接使用水文标准库表 st_stbprp_b，无需额外建表
-- 列映射: stcd→站点编码, stnm→站点名称, sttp→站点类型,
--         bsnm→流域名称, addvcd→行政区划编码, rvnm→所在河流

-- 2. ABAC 数据访问策略表
CREATE TABLE ss_sys_data_policy (
  id          VARCHAR(36)  PRIMARY KEY COMMENT '策略ID',
  name        VARCHAR(100) NOT NULL COMMENT '策略名称: 如"长江流域全部站点"',
  description VARCHAR(500) COMMENT '策略描述',
  expression  TEXT         NOT NULL COMMENT '策略表达式: basin_code:CHANGJIANG',
  priority    INT          DEFAULT 0 COMMENT '优先级(越大越优先)',
  effect      VARCHAR(10)  DEFAULT 'ALLOW' COMMENT 'ALLOW/DENY',
  role_id     VARCHAR(36)  COMMENT '绑定角色ID(NULL=全局策略)',
  create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT 'ABAC数据访问策略表';

CREATE INDEX idx_policy_role ON ss_sys_data_policy(role_id);
CREATE INDEX idx_policy_effect ON ss_sys_data_policy(effect);

-- =============================================
-- 表名统一使用 ss_ 前缀（已全部迁移完成）
-- =============================================
-- 已废弃的表: ss_sys_roles_stations, ss_sys_users_stations → 迁移到 ss_sys_data_policy
-- 已废弃的表: ss_sys_office → 去掉单位概念
