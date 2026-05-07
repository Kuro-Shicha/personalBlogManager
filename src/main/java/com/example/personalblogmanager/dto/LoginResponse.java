package com.example.personalblogmanager.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
//登录出参
@Data
@AllArgsConstructor
public class LoginResponse {
    private String token;
    private UserVO user;
}
