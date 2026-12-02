package com.norm.timemall.app.base.security;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class BotTempTokenManager {

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public static final String TOKEN_PREFIX = "BV_BOT_TEMP_";
    private static final String REDIS_KEY_PREFIX = "auth:bot_temp_token:";

    /**
     * 生成一次性 Bot 临时令牌
     *
     * @param userId     归属用户ID
     * @param allowedUri 允许调用的精确 URI（建议传入，防横向越权；传 null 则不限具体路径）
     * @param scopes     允许的操作权限集合
     * @param ttlSeconds 有效期（秒），建议 30 ~ 120 秒
     * @return 完整 Token（如 BV_BOT_TEMP_9f8a7b...）
     */
    public String generateToken(String userId, String brandId, String allowedUri, List<String> scopes, long ttlSeconds) {
        String rawToken = TOKEN_PREFIX + UUID.randomUUID().toString().replace("-", "");
        BotTempTokenCache cachedToken = new BotTempTokenCache(userId, brandId, allowedUri, scopes);
        try {
            String json = objectMapper.writeValueAsString(cachedToken);
            redisTemplate.opsForValue().set(REDIS_KEY_PREFIX + rawToken, json, Duration.ofSeconds(ttlSeconds));
            return rawToken;
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("序列化 BotTempToken 失败", e);
        }
    }


    public BotTempTokenCache consumeToken(String rawToken) {
        if (!StringUtils.hasText(rawToken) || !rawToken.startsWith(TOKEN_PREFIX)) {
            return null;
        }
        String json = redisTemplate.opsForValue().getAndDelete(REDIS_KEY_PREFIX + rawToken);
        if (!StringUtils.hasText(json)) {
            return null;
        }
        try {
            return objectMapper.readValue(json, BotTempTokenCache.class);
        } catch (JsonProcessingException e) {
            return null;
        }
    }
}