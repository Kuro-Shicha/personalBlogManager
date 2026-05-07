package com.example.personalblogmanager.service.impl;

import com.example.personalblogmanager.common.UserSession;
import com.example.personalblogmanager.config.AppProperties;
import com.example.personalblogmanager.entity.User;
import com.example.personalblogmanager.service.TokenService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TokenServiceImpl implements TokenService {

    private final AppProperties appProperties;
    private final Map<String, UserSession> tokenStore = new ConcurrentHashMap<>();

    public TokenServiceImpl(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    @Override
    public String createToken(User user) {
        String token = UUID.randomUUID().toString().replace("-", "");
        LocalDateTime expireAt = LocalDateTime.now().plusHours(appProperties.getAuth().getExpireHours());
        tokenStore.put(token, new UserSession(user.getId(), user.getUsername(), user.getRole(), user.getNickname(), expireAt));
        return token;
    }

    @Override
    public UserSession getSession(String token) {
        UserSession session = tokenStore.get(token);
        if (session == null) {
            return null;
        }
        if (session.getExpireAt().isBefore(LocalDateTime.now())) {
            tokenStore.remove(token);
            return null;
        }
        return session;
    }

    @Override
    public void removeToken(String token) {
        if (token != null && !token.isBlank()) {
            tokenStore.remove(token);
        }
    }
}
