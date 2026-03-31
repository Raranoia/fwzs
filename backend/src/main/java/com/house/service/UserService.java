package com.house.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.house.dao.entity.User;
import com.house.dto.request.LoginRequest;
import com.house.dto.request.RegisterRequest;
import com.house.dto.request.UpdateProfileRequest;
import com.house.dto.response.UserInfoDTO;

public interface UserService {

    void register(RegisterRequest request);

    /**
     * 登录，返回 JWT token
     */
    String login(LoginRequest request);

    UserInfoDTO getCurrentUserInfo(Long userId);

    IPage<User> adminListUsers(int pageNo, int pageSize, Integer role, Integer status);

    void updateStatus(Long id, Integer status);

    void updateRole(Long id, Integer role);

    void updateProfile(Long userId, UpdateProfileRequest request);

    void changePassword(Long userId, String oldPassword, String newPassword);
}

