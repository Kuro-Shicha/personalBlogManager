package com.example.personalblogmanager.controller;

import com.example.personalblogmanager.common.AuthContext;
import com.example.personalblogmanager.common.Result;
import com.example.personalblogmanager.config.AppProperties;
import com.example.personalblogmanager.dto.LoginRequest;
import com.example.personalblogmanager.dto.LoginResponse;
import com.example.personalblogmanager.dto.PasswordUpdateRequest;
import com.example.personalblogmanager.dto.RegisterRequest;
import com.example.personalblogmanager.dto.UserProfileUpdateRequest;
import com.example.personalblogmanager.dto.UserVO;
import com.example.personalblogmanager.service.TokenService;
import com.example.personalblogmanager.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final TokenService tokenService;
    private final AppProperties appProperties;

    public UserController(UserService userService, TokenService tokenService, AppProperties appProperties) {
        this.userService = userService;
        this.tokenService = tokenService;
        this.appProperties = appProperties;
    }

    @PostMapping("/register")
    public Result<UserVO> register(@RequestBody RegisterRequest request) {
        return Result.success(userService.register(request));
    }

    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody LoginRequest request) {
        return Result.success(userService.login(request));
    }

    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader(value = "X-Auth-Token", required = false) String token) {
        tokenService.removeToken(token);
        return Result.success();
    }

    @GetMapping("/me")
    public Result<UserVO> me() {
        return Result.success(userService.getProfile(AuthContext.requireUserId()));
    }

    @PutMapping("/profile")
    public Result<UserVO> updateProfile(@RequestBody UserProfileUpdateRequest request) {
        return Result.success(userService.updateProfile(AuthContext.requireUserId(), request));
    }

    @PutMapping("/password")
    public Result<Void> updatePassword(@RequestBody PasswordUpdateRequest request) {
        userService.updatePassword(AuthContext.requireUserId(), request);
        return Result.success();
    }

    @GetMapping("/auth-header")
    public Result<String> authHeader() {
        return Result.success(appProperties.getAuth().getHeaderName());
    }
}
