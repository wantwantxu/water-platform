package com.bixww.auth.basic.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.concurrent.TimeUnit;

/**
 * 登录 Token Redis 管理服务
 * 用于实现单账号登录、互踢、主动失效等能力
 * 由 BasicSecurityAutoConfiguration 注册
 */
public class LoginTokenRedisService {

    private static final String LOGIN_TOKEN_KEY = "login:token:";

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 保存（或覆盖）用户当前有效 token jti
     *
     * @param username 用户名
     * @param jti token 唯一标识
     * @param expireMinutes 过期时间（分钟）
     */
    public void save(String username, String jti, long expireMinutes) {
        stringRedisTemplate.opsForValue().set(
                buildKey(username),
                jti,
                expireMinutes,
                TimeUnit.MINUTES
        );
    }

    /**
     * 获取用户当前有效的 token jti
     */
    public String get(String username) {
        return stringRedisTemplate.opsForValue().get(buildKey(username));
    }

    /**
     * 判断 token 是否仍然有效（用于 Filter 校验）
     */
    public boolean isValid(String username, String jti) {
        String redisJti = get(username);
        return redisJti != null && redisJti.equals(jti);
    }

    /**
     * 主动注销 / 踢下线
     */
    public void remove(String username) {
        stringRedisTemplate.delete(buildKey(username));
    }

    /**
     * 刷新 Redis 中的过期时间（滑动过期）
     */
    public void refreshExpire(String username, long expireMinutes) {
        stringRedisTemplate.expire(
                buildKey(username),
                expireMinutes,
                TimeUnit.MINUTES
        );
    }

    private String buildKey(String username) {
        return LOGIN_TOKEN_KEY + username;
    }
}
