-- 告警检测去重唯一约束
-- 用于 INSERT ... ON CONFLICT DO NOTHING 去重机制
-- 替代原 Spark LEFT ANTI JOIN + MyBatis existsWarnLog() 双重检查

-- 1. 添加唯一约束（如果尚不存在）
-- 注意：执行前请确认 ss_warn_log 表中不存在 stcd + warn_type + tm 的重复数据
-- 如有重复数据，需先清理后再执行此脚本
ALTER TABLE ss_warn_log ADD CONSTRAINT uk_warn_log_stcd_type_tm UNIQUE (stcd, warn_type, tm);
