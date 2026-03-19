package com.shop.ai.ai;

import com.shop.ai.config.AIConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.concurrent.TimeUnit;

/**
 * AI限流实现类
 *
 * 基于Redis实现令牌桶算法的限流
 *
 * @author 开发者姓名
 * @version 1.0
 * @since 2024-01-01
 */
@Component
@Slf4j
public class AIRateLimiter {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private AIConfig aiConfig;

    private static final String RATE_LIMIT_KEY_PREFIX = "ai:rate_limit:";
    private static final String GLOBAL_LIMIT_KEY = RATE_LIMIT_KEY_PREFIX + "global";
    private static final String USER_LIMIT_KEY_PREFIX = RATE_LIMIT_KEY_PREFIX + "user:";
    private static final String API_KEY_LIMIT_KEY_PREFIX = RATE_LIMIT_KEY_PREFIX + "apikey:";

    /**
     * 检查是否允许请求
     */
    public boolean allowRequest(AIPriority priority) {
        try {
            if (!aiConfig.isRateLimitEnabled()) {
                return true;
            }

            long currentTime = Instant.now().toEpochMilli();
            int limit = aiConfig.getRateLimitForPriority(priority.getCode());

            // 1. 检查全局限制
            if (!allowGlobalRequest(limit, currentTime)) {
                log.warn("Global rate limit exceeded for priority: {}", priority);
                return false;
            }

            // 2. 检查用户限制（如果有用户ID）
            Long userId = getCurrentUserId();
            if (userId != null && !allowUserRequest(userId, limit, currentTime)) {
                log.warn("User rate limit exceeded for user: {}, priority: {}", userId, priority);
                return false;
            }

            // 3. 检查API密钥限制
            String apiKey = getCurrentApiKey();
            if (apiKey != null && !allowApiKeyRequest(apiKey, limit, currentTime)) {
                log.warn("API key rate limit exceeded for apiKey: {}, priority: {}", apiKey, priority);
                return false;
            }

            return true;

        } catch (Exception e) {
            log.error("Rate limit check failed: {}", e.getMessage(), e);
            // 限流检查失败时，为了安全起见，拒绝请求
            return false;
        }
    }

    /**
     * 全局请求限制
     */
    private boolean allowGlobalRequest(int limit, long currentTime) {
        String key = GLOBAL_LIMIT_KEY + ":" + getTimeWindow(currentTime);
        return allowRequest(key, limit, currentTime);
    }

    /**
     * 用户请求限制
     */
    private boolean allowUserRequest(Long userId, int limit, long currentTime) {
        String key = USER_LIMIT_KEY_PREFIX + userId + ":" + getTimeWindow(currentTime);
        return allowRequest(key, limit, currentTime);
    }

    /**
     * API密钥请求限制
     */
    private boolean allowApiKeyRequest(String apiKey, int limit, long currentTime) {
        String key = API_KEY_LIMIT_KEY_PREFIX + apiKey + ":" + getTimeWindow(currentTime);
        return allowRequest(key, limit, currentTime);
    }

    /**
     * 令牌桶算法实现
     */
    private boolean allowRequest(String key, int limit, long currentTime) {
        try {
            // 获取当前令牌数
            Integer currentTokens = (Integer) redisTemplate.opsForValue().get(key);
            if (currentTokens == null) {
                // 首次请求，初始化令牌桶
                redisTemplate.opsForValue().set(key, limit - 1, 1, TimeUnit.MINUTES);
                return true;
            }

            if (currentTokens > 0) {
                // 还有令牌，允许请求
                redisTemplate.opsForValue().decrement(key, 1);
                return true;
            } else {
                // 令牌耗尽，拒绝请求
                return false;
            }

        } catch (Exception e) {
            log.error("Redis operation failed for key: {}: {}", key, e.getMessage());
            // Redis操作失败时，为了安全起见，拒绝请求
            return false;
        }
    }

    /**
     * 获取当前时间窗口（分钟）
     */
    private String getTimeWindow(long currentTime) {
        // 计算当前分钟数
        long minutes = currentTime / (60 * 1000);
        return String.valueOf(minutes);
    }

    /**
     * 获取当前用户ID
     */
    private Long getCurrentUserId() {
        // 从SecurityContext中获取当前用户ID
        // 简化实现，实际应该从SecurityContext中获取
        return null;
    }

    /**
     * 获取当前API密钥
     */
    private String getCurrentApiKey() {
        // 从请求头中获取API密钥
        // 简化实现，实际应该从请求上下文中获取
        return null;
    }

    /**
     * 获取当前请求的限流信息
     */
    public RateLimitInfo getRateLimitInfo(AIPriority priority) {
        try {
            if (!aiConfig.isRateLimitEnabled()) {
                return new RateLimitInfo(true, Integer.MAX_VALUE, 0);
            }

            int limit = aiConfig.getRateLimitForPriority(priority.getCode());
            long currentTime = Instant.now().toEpochMilli();
            String key = GLOBAL_LIMIT_KEY + ":" + getTimeWindow(currentTime);

            Integer remaining = (Integer) redisTemplate.opsForValue().get(key);
            if (remaining == null) {
                remaining = limit;
            }

            return new RateLimitInfo(true, limit, remaining);

        } catch (Exception e) {
            log.error("Failed to get rate limit info: {}", e.getMessage(), e);
            return new RateLimitInfo(false, 0, 0);
        }
    }

    /**
     * 重置限流计数器
     */
    public void resetRateLimit() {
        try {
            redisTemplate.delete(redisTemplate.keys(RATE_LIMIT_KEY_PREFIX + "*"));
            log.info("Rate limit counters reset successfully");
        } catch (Exception e) {
            log.error("Failed to reset rate limit counters: {}", e.getMessage(), e);
        }
    }

    /**
     * 清理过期的限流记录
     */
    public void cleanupExpiredRecords() {
        try {
            // Redis会自动过期，这里不需要额外清理
            log.debug("Rate limit cleanup completed");
        } catch (Exception e) {
            log.error("Failed to cleanup rate limit records: {}", e.getMessage(), e);
        }
    }

    /**
     * 限流信息类
     */
    public static class RateLimitInfo {
        private final boolean enabled;
        private final int limit;
        private final int remaining;

        public RateLimitInfo(boolean enabled, int limit, int remaining) {
            this.enabled = enabled;
            this.limit = limit;
            this.remaining = remaining;
        }

        public boolean isEnabled() {
            return enabled;
        }

        public int getLimit() {
            return limit;
        }

        public int getRemaining() {
            return remaining;
        }

        @Override
        public String toString() {
            return "RateLimitInfo{" +
                    "enabled=" + enabled +
                    ", limit=" + limit +
                    ", remaining=" + remaining +
                    '}';
        }
    }
}