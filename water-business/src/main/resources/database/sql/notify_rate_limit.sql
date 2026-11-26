-- 通知规则：重复报警时间窗口（分钟）与窗口内最大通知次数
ALTER TABLE ss_config_notify_rule
    ADD COLUMN IF NOT EXISTS repeat_window_minutes INTEGER;

ALTER TABLE ss_config_notify_rule
    ADD COLUMN IF NOT EXISTS max_notify_count INTEGER;

COMMENT ON COLUMN ss_config_notify_rule.repeat_window_minutes IS '重复报警时间窗口（分钟），0或NULL表示不限制';
COMMENT ON COLUMN ss_config_notify_rule.max_notify_count IS '时间窗口内最大通知次数，0或NULL表示不限制';
