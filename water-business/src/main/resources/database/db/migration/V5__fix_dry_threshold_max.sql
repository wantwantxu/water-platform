-- 枯水黄/橙/红阈值统一：偏低类存 threshold_max，判定 value ≤ threshold_max
-- 1) 将误存在 threshold_min 的用户阈值迁到 threshold_max（当 max 为空或为 9999 占位时）
UPDATE ss_config_warn
SET threshold_max = threshold_min,
    threshold_min = NULL,
    update_time = NOW()
WHERE warn_type IN (
    'water_dry_yellow', 'water_dry_orange', 'water_dry_red',
    'flow_dry_yellow', 'flow_dry_orange', 'flow_dry_red',
    'water_dry', 'flow_dry'
  )
  AND threshold_min IS NOT NULL
  AND (
        threshold_max IS NULL
        OR threshold_max >= 9999
      );

-- 2) 清理残留占位 max=9999 且已无有效 min 的脏数据
UPDATE ss_config_warn
SET threshold_max = NULL,
    update_time = NOW()
WHERE warn_type IN (
    'water_dry_yellow', 'water_dry_orange', 'water_dry_red',
    'flow_dry_yellow', 'flow_dry_orange', 'flow_dry_red',
    'water_dry', 'flow_dry'
  )
  AND threshold_min IS NULL
  AND threshold_max >= 9999;
