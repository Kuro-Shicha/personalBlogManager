package com.example.personalblogmanager.service;

import com.example.personalblogmanager.common.UserSession;
import com.example.personalblogmanager.entity.User;

public interface TokenService {
    String createToken(User user);

    UserSession getSession(String token);

    void removeToken(String token);
}
