package com.norm.timemall.app.base.pojo.dto;

import java.util.List;

public record BotTempTokenRequestDTO(
        String allowedUri,
        List<String> scopes,
        Long ttlSeconds
) {
    public BotTempTokenRequestDTO {
        if (ttlSeconds == null || ttlSeconds <= 0 || ttlSeconds > 300) {
            ttlSeconds = 60L;
        }
    }

    public static BotTempTokenRequestDTO defaultRequest() {
        return new BotTempTokenRequestDTO(null, null, 60L);
    }
}