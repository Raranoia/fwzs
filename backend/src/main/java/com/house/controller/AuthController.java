package com.house.controller;

import com.house.common.response.ApiResponse;
import com.house.dto.request.ChangePasswordRequest;
import com.house.dto.request.LoginRequest;
import com.house.dto.request.RegisterRequest;
import com.house.dto.request.UpdateProfileRequest;
import com.house.dto.response.UserInfoDTO;
import com.house.service.CaptchaService;
import com.house.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
@Validated
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final CaptchaService captchaService;

    @PostMapping("/register")
    public ApiResponse<Void> register(@Valid @RequestBody RegisterRequest request) {
        userService.register(request);
        return ApiResponse.success();
    }

    @GetMapping("/captcha")
    public ApiResponse<java.util.Map<String, String>> captcha() {
        return ApiResponse.success(captchaService.generate());
    }

    @PostMapping("/login")
    public ApiResponse<String> login(@Valid @RequestBody LoginRequest request) {
        if (!captchaService.validate(request.getCaptchaId(), request.getCaptchaCode())) {
            return ApiResponse.error(1001, "验证码错误或已过期");
        }
        String token = userService.login(request);
        return ApiResponse.success(token);
    }

    @GetMapping("/me")
    public ApiResponse<UserInfoDTO> me(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        UserInfoDTO dto = userService.getCurrentUserInfo(userId);
        return ApiResponse.success(dto);
    }

    @PostMapping("/profile")
    public ApiResponse<Void> updateProfile(@Valid @RequestBody UpdateProfileRequest request,
                                           HttpServletRequest httpServletRequest) {
        Long userId = (Long) httpServletRequest.getAttribute("currentUserId");
        if (userId == null) {
            return ApiResponse.error(401, "未登录");
        }
        userService.updateProfile(userId, request);
        return ApiResponse.success();
    }

    @PostMapping("/change-password")
    public ApiResponse<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request,
                                            HttpServletRequest httpServletRequest) {
        Long userId = (Long) httpServletRequest.getAttribute("currentUserId");
        if (userId == null) {
            return ApiResponse.error(401, "未登录");
        }
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            return ApiResponse.error(1002, "两次输入的新密码不一致");
        }
        userService.changePassword(userId, request.getOldPassword(), request.getNewPassword());
        return ApiResponse.success();
    }
}

