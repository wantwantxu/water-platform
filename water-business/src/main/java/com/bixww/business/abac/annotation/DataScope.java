package com.bixww.business.abac.annotation;

import java.lang.annotation.*;

/**
 * 数据范围过滤注解
 *
 * 在 Mapper 接口方法上标注此注解，MyBatis 拦截器将自动追加站点过滤条件。
 *
 * 使用示例：
 * <pre>
 * &#64;DataScope(stationField = "stcd")
 * List&lt;SsWaterData&gt; listWaterData(SsWaterQuery query);
 * </pre>
 *
 * 拦截器将自动将 SQL 从：
 *   SELECT * FROM ss_water_data WHERE date > ?
 * 转换为：
 *   SELECT * FROM ss_water_data WHERE date > ? AND stcd IN ('60105000','60105100',...)
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface DataScope {

    /**
     * 站点字段名（数据库列名）
     * 默认为 "stcd"，如业务表中站点字段名不同可自定义
     */
    String stationField() default "stcd";

    /**
     * 表别名（用于 JOIN 查询时指定表别名）
     * 例如 stationField = "stcd", tableAlias = "t"
     * 将生成 AND t.stcd IN (...)
     */
    String tableAlias() default "";
}
