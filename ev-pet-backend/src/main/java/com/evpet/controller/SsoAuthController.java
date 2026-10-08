package com.evpet.controller;

import com.evpet.service.AuthService;
import com.evpet.service.SsoOidcService;
import com.evpet.vo.LoginVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import static com.evpet.service.SsoOidcService.stringClaim;

/**
 * pnkx 统一登录（SSO）入口：
 * /api/auth/sso/login → 302 pnkx 授权页；
 * /api/auth/sso/callback → 换用户信息、映射本地账号、签发本系统 token，
 * 经 URL fragment 回跳前端。路径在用户端鉴权白名单（/api/auth/**）内。
 */
@Slf4j
@RestController
@RequestMapping("/api/auth/sso")
public class SsoAuthController {

    private final AuthService authService;
    private final SsoOidcService ssoOidcService;

    @Value("${sso.frontend-uri:http://localhost:5173}")
    private String frontendUri;

    public SsoAuthController(AuthService authService, SsoOidcService ssoOidcService) {
        this.authService = authService;
        this.ssoOidcService = ssoOidcService;
    }

    @GetMapping("/login")
    public void login(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (!ssoOidcService.enabled()) {
            response.sendError(404, "SSO 未启用");
            return;
        }
        response.sendRedirect(ssoOidcService.buildAuthorizeUrl(callbackUri(request)));
    }

    @GetMapping("/callback")
    public void callback(@RequestParam(value = "code", required = false) String code,
                         @RequestParam(value = "state", required = false) String state,
                         @RequestParam(value = "error", required = false) String error,
                         HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (!ssoOidcService.enabled()) {
            response.sendError(404, "SSO 未启用");
            return;
        }
        if (error != null) {
            redirectFailure(response, "pnkx 授权失败：" + error);
            return;
        }
        if (code == null || !ssoOidcService.consumeState(state)) {
            redirectFailure(response, "SSO 状态校验失败，请重新登录");
            return;
        }
        try {
            Map<String, Object> claims = ssoOidcService.exchangeCodeForUserInfo(code, callbackUri(request));
            LoginVO vo = authService.loginWithSso(
                    stringClaim(claims, "sub"),
                    stringClaim(claims, "name"));
            String payloadJson = new com.fasterxml.jackson.databind.ObjectMapper()
                    .writeValueAsString(java.util.Map.of(
                            "token", vo.getToken(),
                            "user", vo.getUser(),
                            "pet", vo.getPet()));
            response.sendRedirect(frontendUri + "/sso/callback#payload=" + urlEncode(payloadJson));
        } catch (Exception e) {
            log.error("SSO 登录失败", e);
            redirectFailure(response, "SSO 登录失败：" + e.getMessage());
        }
    }

    private String callbackUri(HttpServletRequest request) {
        return ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/auth/sso/callback").build().toUriString();
    }

    private void redirectFailure(HttpServletResponse response, String message) throws IOException {
        response.sendRedirect(frontendUri + "/login?sso_error=" + urlEncode(message));
    }

    private static String urlEncode(String value) {
        try {
            return URLEncoder.encode(value, StandardCharsets.UTF_8.name());
        } catch (UnsupportedEncodingException e) {
            return value;
        }
    }
}
