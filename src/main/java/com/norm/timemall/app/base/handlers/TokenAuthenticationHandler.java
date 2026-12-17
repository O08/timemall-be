package com.norm.timemall.app.base.handlers;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSSigner;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.norm.timemall.app.base.exception.QuickMessageException;
import com.norm.timemall.app.base.mo.Brand;
import com.norm.timemall.app.base.security.AiSecurityProperties;
import com.norm.timemall.app.base.service.AccountService;
import com.norm.timemall.app.base.service.BaseSysOauthCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;
import java.util.Date;
import java.util.List;

/**
 * oauth2 handler
 */

@Component
public class TokenAuthenticationHandler {
    @Autowired
    private BaseSysOauthCodeService baseSysOauthCodeService;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private AiSecurityProperties aiSecurityProperties;

    @Autowired
    private AccountService accountService;

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final String REFRESH_KEY_PREFIX = "oauth:refresh:";
    private static final Duration REFRESH_TOKEN_TTL = Duration.ofDays(30); // 30天有效期

    //  统一消费凭证
    public String consumeCredential(String grantType, String code, String refreshToken) {
        String userId = switch (grantType) {
            case "authorization_code" -> consumeJwtCode(code);
            case "refresh_token"      -> consumeRefreshToken(refreshToken);
            default -> throw new QuickMessageException("unsupported grant_type");
        };

        if (userId == null) {
            throw new QuickMessageException("credential invalid or expired");
        }
        return userId;
    }

    // 生成不透明 Refresh Token 并存入 Redis（TTL 30天）
    public String createRefreshToken(String userId) {
        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);
        String refreshToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        redisTemplate.opsForValue().set(
                REFRESH_KEY_PREFIX + refreshToken,
                userId,
                REFRESH_TOKEN_TTL
        );
        return refreshToken;
    }

    // 签发业务 Access Token
    public String createOauthToken(String userId) {
        try {
            Brand user = accountService.findBrandInfoByUserId(userId);
            JWTClaimsSet claimsSet = new JWTClaimsSet.Builder()
                    .subject(user.getCustomerId())
                    .claim("unm", user.getBrandName())
                    .claim("bid", user.getId())
                    .claim("authorities", List.of("ROLE_AI_BOT"))
                    .expirationTime(new Date(System.currentTimeMillis() + 86400 * 1000))
                    .build();

            JWSSigner signer = new MACSigner(aiSecurityProperties.getJwtSecret().getBytes(StandardCharsets.UTF_8));
            SignedJWT signedJWT = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claimsSet);
            signedJWT.sign(signer);
            return signedJWT.serialize();
        } catch (Exception e) {
            throw new QuickMessageException("Failed to generate JWT");
        }
    }

    private String consumeJwtCode(String code) {
        if (code == null || code.isBlank()) return null;
        String userId = baseSysOauthCodeService.findUserIdUsingCode(code);
        if (userId != null) {
            baseSysOauthCodeService.removeOneJwtCode(code);
        }
        return userId;
    }

    private String consumeRefreshToken(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) return null;
        // 原子操作：查出 userId 并立即删除旧 Token（Redis 6.2+ 原生支持）
        return redisTemplate.opsForValue().getAndDelete(REFRESH_KEY_PREFIX + refreshToken);
    }
}
