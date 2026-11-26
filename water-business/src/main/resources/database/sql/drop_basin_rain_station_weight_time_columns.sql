-- 移除流域雨量站权重表的生效/失效时间字段
ALTER TABLE ss_basin_rain_station_weight DROP COLUMN IF EXISTS effective_time;
ALTER TABLE ss_basin_rain_station_weight DROP COLUMN IF EXISTS expire_time;
