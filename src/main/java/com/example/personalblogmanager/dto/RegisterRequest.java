package com.example.personalblogmanager.dto;

import lombok.Data;
//注册入参
@Data
public class RegisterRequest {
    private String username;
    private String password;
    private String nickname;
}
