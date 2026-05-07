package com.example.personalblogmanager.dto;

import lombok.Data;

@Data
public class UserProfileUpdateRequest {
    private String nickname;
    private String avatar;
    private String intro;
}
