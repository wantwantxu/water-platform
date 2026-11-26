-- 为值班人员增加微信公众号 OpenID 字段，由用户手动录入。
ALTER TABLE ss_personnel_info ADD COLUMN IF NOT EXISTS wechat_id varchar(64);
COMMENT ON COLUMN ss_personnel_info.wechat_id IS '微信公众号OpenID（手动录入）';
