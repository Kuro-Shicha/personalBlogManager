package com.example.personalblogmanager.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.personalblogmanager.common.ApiException;
import com.example.personalblogmanager.dto.LoginRequest;
import com.example.personalblogmanager.dto.LoginResponse;
import com.example.personalblogmanager.dto.PasswordUpdateRequest;
import com.example.personalblogmanager.dto.RegisterRequest;
import com.example.personalblogmanager.dto.UserProfileUpdateRequest;
import com.example.personalblogmanager.dto.UserVO;
import com.example.personalblogmanager.entity.User;
import com.example.personalblogmanager.mapper.UserMapper;
import com.example.personalblogmanager.service.OperationLogService;
import com.example.personalblogmanager.service.TokenService;
import com.example.personalblogmanager.service.UserService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private static final String ROLE_ADMIN = "ADMIN";
    private static final String ROLE_BLOGGER = "BLOGGER";

    private final TokenService tokenService;
    private final OperationLogService operationLogService;

    public UserServiceImpl(TokenService tokenService, OperationLogService operationLogService) {
        this.tokenService = tokenService;
        this.operationLogService = operationLogService;
    }

    @Override
    public UserVO register(RegisterRequest request) {
        validateUsernameAndPassword(request.getUsername(), request.getPassword());
        User exist = lambdaQuery().eq(User::getUsername, request.getUsername()).one();
        if (exist != null) {
            throw new ApiException("用户名已存在");
        }
        User user = new User();
        user.setUsername(request.getUsername().trim());
        user.setPassword(md5(request.getPassword()));
        user.setRole(ROLE_BLOGGER);
        user.setNickname(StringUtils.hasText(request.getNickname()) ? request.getNickname().trim() : request.getUsername().trim());
        user.setLoginFailCount(0);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        save(user);
        return toUserVO(user);
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        validateUsernameAndPassword(request.getUsername(), request.getPassword());
        User user = lambdaQuery().eq(User::getUsername, request.getUsername().trim()).one();
        if (user == null) {
            throw new ApiException("用户不存在");
        }
        if (user.getLockUntil() != null && user.getLockUntil().isAfter(LocalDateTime.now())) {
            throw new ApiException("输入错误超过3次，请15分钟后再试" + user.getLockUntil());
        }
        if (!md5(request.getPassword()).equals(user.getPassword())) {
            int failCount = user.getLoginFailCount() == null ? 0 : user.getLoginFailCount();
            failCount++;
            user.setLoginFailCount(failCount);
            if (failCount >= 3) {
                user.setLockUntil(LocalDateTime.now().plusMinutes(15));
                user.setLoginFailCount(0);
            }
            user.setUpdateTime(LocalDateTime.now());
            updateById(user);
            throw new ApiException("用户名或密码错误");
        }
        if (!StringUtils.hasText(user.getRole())) {
            user.setRole(ROLE_BLOGGER);
        }
        user.setLoginFailCount(0);
        user.setLockUntil(null);
        user.setUpdateTime(LocalDateTime.now());
        updateById(user);
        String token = tokenService.createToken(user);
        return new LoginResponse(token, toUserVO(user));
    }

    @Override
    public UserVO getProfile(Integer userId) {
        User user = getById(userId);
        if (user == null) {
            throw new ApiException("用户不存在");
        }
        return toUserVO(user);
    }

    @Override
    public UserVO updateProfile(Integer userId, UserProfileUpdateRequest request) {
        User user = getById(userId);
        if (user == null) {
            throw new ApiException("用户不存在");
        }
        user.setNickname(StringUtils.hasText(request.getNickname()) ? request.getNickname().trim() : user.getNickname());
        user.setAvatar(request.getAvatar());
        user.setIntro(request.getIntro());
        user.setUpdateTime(LocalDateTime.now());
        updateById(user);
        operationLogService.record(userId, "UPDATE_PROFILE", "修改个人信息");
        return toUserVO(user);
    }

    @Override
    public void updatePassword(Integer userId, PasswordUpdateRequest request) {
        if (!StringUtils.hasText(request.getOldPassword()) || !StringUtils.hasText(request.getNewPassword())) {
            throw new ApiException("请输入旧密码和新密码");
        }
        User user = getById(userId);
        if (user == null) {
            throw new ApiException("用户不存在");
        }
        if (!md5(request.getOldPassword()).equals(user.getPassword())) {
            throw new ApiException("原密码错误");
        }
        validatePassword(request.getNewPassword());
        user.setPassword(md5(request.getNewPassword()));
        user.setUpdateTime(LocalDateTime.now());
        updateById(user);

        operationLogService.record(userId, "UPDATE_PASSWORD", "修改登录密码");
    }
    private void validateUsername(String username){
        String USERNAME_REGEX = "^[a-zA-Z0-9_]{2,12}$";
        if (!username.matches(USERNAME_REGEX)) {
            throw new ApiException("用户名需为2-12位字母、数字或下划线") ;
        }
    }
    private void validatePassword(String password){

        String PASSWORD_REGEX = "^[a-zA-Z0-9#$%]{8,15}$";

        if (!password.matches(PASSWORD_REGEX)) {
            throw new ApiException("密码需为8-15位，且只包含字母、数字、#$%") ;
        }
        int score = 0;
        if (password.matches(".*[A-Z].*")) {
            score++;
        }
        if (password.matches(".*[a-z].*")) {
            score++;
        }
        if (password.matches(".*\\d.*")) {
            score++;
        }
        if (password.matches(".*[#$%].*")) {
            score++;
        }
        if (score < 3) {
            throw new ApiException("密码需至少包含大写、小写、数字、特殊字符中的3种");
        }
    }
    private void validateUsernameAndPassword(String username, String password) {
        validateUsername(username);
        validatePassword(password);
    }

    private String md5(String text) {
        return DigestUtils.md5DigestAsHex(text.getBytes(StandardCharsets.UTF_8));
    }

    private UserVO toUserVO(User user) {
        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user, userVO);
        if (!StringUtils.hasText(userVO.getRole())) {
            userVO.setRole(ROLE_BLOGGER);
        }
        if (ROLE_ADMIN.equalsIgnoreCase(userVO.getRole())) {
            userVO.setRole(ROLE_ADMIN);
        }
        return userVO;
    }
}