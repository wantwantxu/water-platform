-- 钉钉机器人「自定义关键词」安全设置：发送正文需包含关键词
ALTER TABLE ss_config_channel_account
    ADD COLUMN IF NOT EXISTS keyword varchar(100);

COMMENT ON COLUMN ss_config_channel_account.keyword IS '钉钉自定义关键词；开启关键词校验时填写，发送时自动拼入正文';
