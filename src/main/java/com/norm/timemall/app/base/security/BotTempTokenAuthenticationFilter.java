package com.norm.timemall.app.base.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class BotTempTokenAuthenticationFilter extends OncePerRequestFilter {

    private final BotTempTokenAuthenticationProvider botTempTokenAuthenticationProvider;

    private static final String BEARER_PREFIX = "Bearer ";

    public BotTempTokenAuthenticationFilter(BotTempTokenAuthenticationProvider botTempTokenAuthenticationProvider) {
        this.botTempTokenAuthenticationProvider = botTempTokenAuthenticationProvider;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String header = request.getHeader("Authorization");

        // 非 BV_BOT_TEMP_ 开头，直接静默放行
        if (header == null || !header.startsWith(BEARER_PREFIX + BotTempTokenManager.TOKEN_PREFIX)) {
            filterChain.doFilter(request, response);
            return;
        }

        String rawToken = header.substring(BEARER_PREFIX.length()).trim();
        try {
            // 读取 验证 零时令牌PatUserDetails
            PatUserDetails userDetails = botTempTokenAuthenticationProvider.validateAndConsume(rawToken, request.getRequestURI());

            // 合并原有权限（包含 ROLE_AI_BOT）与细粒度 Scope
            List<GrantedAuthority> authorities = new ArrayList<>(userDetails.getAuthorities());

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(userDetails, null, authorities);

            SecurityContextHolder.getContext().setAuthentication(authentication);

            filterChain.doFilter(request, response);

        } catch (Exception failed) {
            SecurityContextHolder.clearContext();
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\": 403, \"msg\": \"Access Deny\"}");
        }
    }
}
