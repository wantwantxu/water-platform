-- 告警通知失败原因，便于界面直接展示（配置缺失、无规则、阿里云错误等）
ALTER TABLE ss_warn_log ADD COLUMN IF NOT EXISTS notify_fail_reason VARCHAR(1000);
