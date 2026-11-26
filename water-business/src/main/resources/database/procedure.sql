-- 确保 PostGIS 扩展已启用
CREATE EXTENSION IF NOT EXISTS postgis;

-- 创建一个存储过程来计算面雨量
CREATE OR REPLACE PROCEDURE calculate_area_rainfall(
    IN start_time TIMESTAMP,
    IN end_time TIMESTAMP,
    IN area_geometry GEOMETRY,
    OUT mean_rainfall DOUBLE PRECISION
)
LANGUAGE plpgsql
AS $$
DECLARE
study_area GEOMETRY;
BEGIN
    -- 定义研究区域
    study_area := area_geometry;

WITH grid AS (
    -- 创建栅格，可根据需要调整行数和列数
    SELECT
        (ST_Dump(
                ST_CreateFishnet(
                        10, 10,  -- 栅格的行数和列数
                        (ST_XMax(study_area) - ST_XMin(study_area)) / 10,
                        (ST_YMax(study_area) - ST_YMin(study_area)) / 10,
                        ST_XMin(study_area), ST_YMin(study_area)
                    )
            )).geom AS geom
    ),
    grid_centroids AS (
-- 计算每个栅格的质心
SELECT
    ST_Centroid(geom) AS centroid
FROM grid
    ),
    interpolated_rainfall AS (
    -- 反距离加权插值计算每个栅格的降雨量
SELECT
    gc.centroid,
    SUM(sr.drp / (ST_Distance(gc.centroid, ST_SetSRID(ST_MakePoint(sb.lgtd, sb.lttd), 4326)) ^ 2)) /
    SUM(1 / (ST_Distance(gc.centroid, ST_SetSRID(ST_MakePoint(sb.lgtd, sb.lttd), 4326)) ^ 2)) AS rainfall
FROM
    grid_centroids gc
    JOIN st_stbprp_b sb ON TRUE
    JOIN st_pptn_r sr ON sb.stcd = sr.stcd
WHERE
    sr.tm >= start_time AND sr.tm < end_time
GROUP BY
    gc.centroid
    )
SELECT
    AVG(rainfall) INTO mean_rainfall
FROM
    interpolated_rainfall;
END;
$$;

-- 示例：定义开始时间、结束时间和区域几何对象
DO $$
DECLARE
start_time TIMESTAMP := '2024-01-01 00:00:00';
    end_time TIMESTAMP := '2024-01-02 00:00:00';
    area_geometry GEOMETRY := ST_MakeEnvelope(110, 30, 111, 31, 4326);
    mean_rainfall DOUBLE PRECISION;
BEGIN
-- 调用存储过程
CALL calculate_area_rainfall(start_time, end_time, area_geometry, mean_rainfall);
-- 输出面雨量
RAISE INFO '面雨量: %', mean_rainfall;
END $$;


--mybatis调用
package com.yourpackage.mapper;

import com.yourpackage.entity.RainfallResult;
import org.apache.ibatis.annotations.Param;

import java.sql.Timestamp;
import java.sql.Types;

public interface RainfallMapper {
    void calculateAreaRainfall(
            @Param("startTime") Timestamp startTime,
            @Param("endTime") Timestamp endTime,
            @Param("areaGeometry") String areaGeometry,
            @Param("result") RainfallResult result
    );
}

<?xml version="1.0" encoding="UTF-8" ?>
<!DOCTYPE mapper
        PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN"
        "http://mybatis.org/dtd/mybatis-3-mapper.dtd">
<mapper namespace="com.yourpackage.mapper.RainfallMapper">
    <select id="calculateAreaRainfall" statementType="CALLABLE">
        {call calculate_area_rainfall(
            #{startTime, mode=IN, jdbcType=TIMESTAMP},
            #{endTime, mode=IN, jdbcType=TIMESTAMP},
            #{areaGeometry, mode=IN, jdbcType=VARCHAR},
            #{result.meanRainfall, mode=OUT, jdbcType=DOUBLE}
        )}
    </select>
</mapper>