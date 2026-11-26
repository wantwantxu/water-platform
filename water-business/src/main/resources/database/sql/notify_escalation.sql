-- 通知规则路由：升级等待时间（分钟）
ALTER TABLE ss_rel_notifyrule_route
    ADD COLUMN IF NOT EXISTS escalation_minutes INTEGER;

COMMENT ON COLUMN ss_rel_notifyrule_route.escalation_minutes IS '当前级别通知发出后，若未确认则等待多少分钟升级到下一级';

-- 通知记录：支持待通知/计划发送时间
ALTER TABLE ss_notify_send_log
    ADD COLUMN IF NOT EXISTS planned_send_time TIMESTAMP;

ALTER TABLE ss_notify_send_log
    ADD COLUMN IF NOT EXISTS notify_level INTEGER;

ALTER TABLE ss_notify_send_log
    ADD COLUMN IF NOT EXISTS notify_rule_id INTEGER;

COMMENT ON COLUMN ss_notify_send_log.planned_send_time IS '计划发送时间（待通知状态使用）';
COMMENT ON COLUMN ss_notify_send_log.notify_level IS '通知规则级别';
COMMENT ON COLUMN ss_notify_send_log.notify_rule_id IS '通知规则ID';
