package com.bixww.auth.abac.cache;

import com.bixww.auth.abac.engine.PolicyEvaluator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.data.redis.listener.Topic;

import java.util.Arrays;

/**
 * 策略缓存管理器
 *
 * 监听 Redis 事件，当站点属性或策略变更时自动刷新缓存。
 * 使用 Redis Pub/Sub 实现多实例间的缓存同步。
 *
 * 注意：此类不标注 @Component，由 DataScopeAutoConfiguration 在
 * PolicyEvaluator 存在时统一注册，避免在缺少 JdbcTemplate 的环境中
 * 因 PolicyEvaluator 未注册而导致启动失败。
 */
public class PolicyCacheManager implements MessageListener {

    private static final Logger log = LoggerFactory.getLogger(PolicyCacheManager.class);

    /** Redis 频道名 */
    private static final String CHANNEL_POLICY_CHANGE = "abac:channel:policy_change";
    private static final String CHANNEL_STATION_CHANGE = "abac:channel:station_change";

    private final PolicyEvaluator policyEvaluator;

    private final StringRedisTemplate redisTemplate;

    /**
     * 构造器注入
     */
    public PolicyCacheManager(PolicyEvaluator policyEvaluator, StringRedisTemplate redisTemplate) {
        this.policyEvaluator = policyEvaluator;
        this.redisTemplate = redisTemplate;
    }

    public void register(RedisMessageListenerContainer container) {
        container.addMessageListener(this, Arrays.<Topic>asList(
                new ChannelTopic(CHANNEL_POLICY_CHANGE),
                new ChannelTopic(CHANNEL_STATION_CHANGE)));
    }

    /**
     * 通知策略变更
     * 当策略 CRUD 操作后调用此方法，通知所有实例刷新缓存
     */
    public void notifyPolicyChange(String roleId) {
        log.info("通知策略变更: roleId={}", roleId);
        // 版本只在发布方递增一次，所有实例通过 Pub/Sub 看到同一个版本。
        policyEvaluator.bumpPolicyVersion();
        redisTemplate.convertAndSend(CHANNEL_POLICY_CHANGE, roleId);
    }

    /**
     * 通知站点属性变更
     * 当站点属性变更后调用此方法，刷新所有表达式缓存
     */
    public void notifyStationChange() {
        log.info("通知站点属性变更");
        policyEvaluator.bumpStationVersion();
        redisTemplate.convertAndSend(CHANNEL_STATION_CHANGE, "ALL");
    }

    @Override
    public void onMessage(Message message, byte[] pattern) {
        String channel = new String(message.getChannel());
        String body = new String(message.getBody());

        log.info("收到缓存刷新通知: channel={}, body={}", channel, body);

        try {
            if (CHANNEL_POLICY_CHANGE.equals(channel)) {
                // 单角色策略变更：刷新策略缓存后，仅增量重算包含该角色的物化组合
                policyEvaluator.refreshCache(body);
                int rebuilt = policyEvaluator.rebuildAffectedScopes(body);
                log.info("策略变更增量重算完成: roleId={}, scopes={}", body, rebuilt);
            } else if (CHANNEL_STATION_CHANGE.equals(channel)) {
                // 站点属性变更：刷新缓存后重算全部已登记组合
                policyEvaluator.refreshAllCache();
                int rebuilt = policyEvaluator.rebuildAffectedScopes(null);
                log.info("站点变更增量重算完成: scopes={}", rebuilt);
            }
        } catch (Exception e) {
            log.error("处理缓存刷新通知失败", e);
        }
    }
}
