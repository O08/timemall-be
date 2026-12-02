package com.norm.timemall.app.base.security;

import com.google.gson.Gson;
import com.norm.timemall.app.base.entity.ErrorVO;
import com.norm.timemall.app.base.enums.CodeEnum;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * @Author: Hutengfei
 * @Description: 匿名用户访问无权限资源时的异常
 * @Date Create in 2019/9/3 21:35
 */
@Component
public class CustomizeAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final BearerTokenAuthenticationEntryPoint oauth2EntryPoint = new BearerTokenAuthenticationEntryPoint();

    @Override
    public void commence(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, AuthenticationException authException) throws ServletException, IOException {
        //  如果是 OAuth2 Bearer Token 校验失败（格式错误、签名不对、已过期等）
        if (authException instanceof OAuth2AuthenticationException oauthEx) {
            // 自动设置标准 HTTP 401 + WWW-Authenticate: Bearer error="invalid_token", error_description="..."
            oauth2EntryPoint.commence(httpServletRequest, httpServletResponse, authException);

            httpServletResponse.setContentType("application/json;charset=utf-8");
            String desc = oauthEx.getError().getDescription(); // 例如: "Jwt expired at..." 或 "An error occurred while attempting to decode the Jwt: Malformed token"
            httpServletResponse.getWriter().write(String.format(
                    "{\"error\":\"%s\",\"error_description\":\"%s\"}",
                    oauthEx.getError().getErrorCode(), // 默认输出 "invalid_token"
                    desc != null ? desc : "Invalid or expired Bearer token"
            ));
            return;
        }


        ErrorVO vo = new ErrorVO(CodeEnum.USER_NOT_LOGIN);
        Gson gson = new Gson();
        httpServletResponse.setContentType("text/json;charset=utf-8");
        httpServletResponse.getWriter().write(gson.toJson(vo));
    }
}