package com.house.service;

import java.util.Map;

public interface CaptchaService {

    /**
     * 生成验证码，返回 captchaId 与 code
     */
    Map<String, String> generate();

    /**
     * 校验验证码（校验后自动失效）
     */
    boolean validate(String id, String code);
}

