package com.example.personalblogmanager.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserVO {
    private Integer id;
    private String username;
    private String role;
    private String nickname;
    private String avatar;
    private String intro;
    private LocalDateTime createTime;
}
