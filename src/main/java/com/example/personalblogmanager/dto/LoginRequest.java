package com.example.personalblogmanager.dto;

import lombok.Data;
//登录入参
@Data
public class LoginRequest {
    private String username;
    private String password;
}
