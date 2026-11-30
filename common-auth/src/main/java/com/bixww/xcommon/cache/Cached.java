// 文件：com.bixww.xcommon.cache.Cached.java
package com.bixww.xcommon.cache;

import java.lang.annotation.*;

/**
 * 给方法打上这个注解，就表示“这个方法的返回结果要被缓存到 Redis”，并且支持一些常用的缓存管理策略。
 *
 * @Cached(key = "'user_info:' + #userId", expireMinutes = 60)
 * public UserVO getUserById(Long userId) { ... }
 *
 * @Cached(key = "'all_goods_today'", expireMinutes = 10, clearPrefix = true, prefix = "goods_today")
 * public List<Goods> refreshGoodsToday() { ... }   // 这个方法执行完会清空所有 goods_today 开头的缓存
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Cached {
    String key();                    // SpEL 支持，如 "#query.stcd" 或 "'list_out_today'"
    int expireMinutes() default 30;  // 过期时间
    boolean clearPrefix() default false; // 是否在修改后自动清前缀
    String prefix() default "cache";     // 用于 clearPrefix
}