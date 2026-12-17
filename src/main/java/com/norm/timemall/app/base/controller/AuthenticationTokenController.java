package com.norm.timemall.app.base.controller;

import com.norm.timemall.app.base.entity.SuccessVO;
import com.norm.timemall.app.base.enums.CodeEnum;
import com.norm.timemall.app.base.helper.SecurityUserHelper;
import com.norm.timemall.app.base.pojo.dto.BotTempTokenRequestDTO;
import com.norm.timemall.app.base.pojo.vo.BotTempTokenRequestVO;
import com.norm.timemall.app.base.security.BotTempTokenManager;
import com.norm.timemall.app.base.security.CustomizeUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;


@RestController
public class AuthenticationTokenController {
    @Autowired
    private BotTempTokenManager tokenManager;



    @GetMapping("/api/v1/base/oauth/check_token")
    public SuccessVO checkToken() {
        // 能进到这里，说明 Spring Security 已经完成了 PAT 或 OAuth2 JWT 验签
        return new SuccessVO(CodeEnum.SUCCESS);
    }

    /**
     * 生成一次性授权临时令牌
     */
    @PostMapping("/api/v1/base/oauth/bot_temp_token")
    public BotTempTokenRequestVO generateBotTempToken(
            @RequestBody(required = false) BotTempTokenRequestDTO req,
            Authentication authentication) {

        CustomizeUser currentUser = (CustomizeUser) authentication.getPrincipal();

        BotTempTokenRequestDTO request = (req != null) ? req : BotTempTokenRequestDTO.defaultRequest();
        String token = tokenManager.generateToken(
                currentUser.getUserId(),
                currentUser.getBrandId(),
                request.allowedUri(),
                request.scopes(),
                request.ttlSeconds()
        );

        BotTempTokenRequestVO vo = new BotTempTokenRequestVO();
        vo.setResponseCode(CodeEnum.SUCCESS);
        vo.setToken(token);
        vo.setTokenType("Bearer");
        vo.setExpiresIn(request.ttlSeconds());

        return vo;
    }

}
