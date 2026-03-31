package com.house.dto.request;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;

@Data
public class LoginRequest {

    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;

    // 验证码 ID（后端生成）
    private String captchaId;

    // 用户输入的验证码
    private String captchaCode;
}

