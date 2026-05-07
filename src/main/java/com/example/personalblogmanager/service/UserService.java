package com.example.personalblogmanager.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.personalblogmanager.dto.LoginRequest;
import com.example.personalblogmanager.dto.LoginResponse;
import com.example.personalblogmanager.dto.PasswordUpdateRequest;
import com.example.personalblogmanager.dto.RegisterRequest;
import com.example.personalblogmanager.dto.UserProfileUpdateRequest;
import com.example.personalblogmanager.dto.UserVO;
import com.example.personalblogmanager.entity.User;

public interface UserService extends IService<User> {
    UserVO register(RegisterRequest request);

    LoginResponse login(LoginRequest request);

    UserVO getProfile(Integer userId);

    UserVO updateProfile(Integer userId, UserProfileUpdateRequest request);

    void updatePassword(Integer userId, PasswordUpdateRequest request);
}
