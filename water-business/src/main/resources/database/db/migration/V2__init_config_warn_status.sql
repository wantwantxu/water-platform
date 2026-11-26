-- 将已有的 status 为 NULL 的报警配置记录补为启用状态
-- 原因：扫描服务增加了 WHERE status = 1 过滤，NULL 的记录会被跳过
UPDATE ss_config_warn
SET status = 1
WHERE status IS NULL;
