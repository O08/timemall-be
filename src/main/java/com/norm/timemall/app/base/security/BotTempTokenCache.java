package com.norm.timemall.app.base.security;


import java.io.Serializable;
import java.util.List;

public record BotTempTokenCache(
        String userId,          // 授权归属的真实用户ID
        String brandId,
        String allowedUri,      // 绑定的目标API路径（如 "/api/v1/bot/order/cancel"），为空则不限制具体路径（仅受全局白名单限制）
        List<String> scopes     // 细粒度权限标识（如 ["order:cancel"]）
) implements Serializable {}