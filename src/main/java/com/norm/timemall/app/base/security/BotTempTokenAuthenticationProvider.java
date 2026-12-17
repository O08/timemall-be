package com.norm.timemall.app.base.security;


import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.util.StringUtils;


public class BotTempTokenAuthenticationProvider {

    private final BotTempTokenManager tokenManager;

    public BotTempTokenAuthenticationProvider(BotTempTokenManager tokenManager) {
        this.tokenManager = tokenManager;
    }

    /**
     * 供 Filter 直接调用的原子验证与核销方法，直接返回 临时身份令牌 PatUserDetails
     */
    public PatUserDetails validateAndConsume(String rawToken, String requestUri) {
        //  读取 Token
        BotTempTokenCache cachedToken = tokenManager.consumeToken(rawToken);
        if (cachedToken == null) {
            throw new BadCredentialsException("Invalid, used, or expired bot temp token");
        }

        //  校验请求路径绑定（防横向越权）
        if (StringUtils.hasText(cachedToken.allowedUri()) && !cachedToken.allowedUri().equals(requestUri)) {
            throw new BadCredentialsException("Bot temp token is not allowed for this URI");
        }

        // 直接构建 临时 PAT  PatUserDetails（自动带有 ROLE_AI_BOT 权限，且绝不触发 CustomizeUser 单点互踢）
        String username = "BotUser_" + cachedToken.userId();
        return new PatUserDetails(cachedToken.userId(), username, cachedToken.brandId(), null);
    }

}