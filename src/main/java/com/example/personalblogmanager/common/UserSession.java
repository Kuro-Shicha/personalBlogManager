package com.example.personalblogmanager.common;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class UserSession {
    private Integer userId;
    private String username;
    private String role;
    private String nickname;
    private LocalDateTime expireAt;
}
