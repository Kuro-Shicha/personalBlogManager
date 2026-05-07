package com.example.personalblogmanager.config;

import com.example.personalblogmanager.common.AuthContext;
import com.example.personalblogmanager.common.UserSession;
import com.example.personalblogmanager.service.TokenService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final TokenService tokenService;
    private final AppProperties appProperties;

    public AuthInterceptor(TokenService tokenService, AppProperties appProperties) {
        this.tokenService = tokenService;
        this.appProperties = appProperties;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String token = request.getHeader(appProperties.getAuth().getHeaderName());
        if (token == null || token.isBlank()) {
            return true;
        }
        UserSession session = tokenService.getSession(token);
        if (session != null) {
            AuthContext.setSession(session);
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        AuthContext.clear();
    }
}
