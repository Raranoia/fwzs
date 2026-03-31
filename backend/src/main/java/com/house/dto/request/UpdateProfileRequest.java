package com.house.dto.request;

import jakarta.validation.constraints.Email;
import lombok.Data;

@Data
public class UpdateProfileRequest {

    private String username;
    private String nickname;

    @Email(message = "邮箱格式不正确")
    private String email;

    private String phone;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 身份证号
     */
    private String idCard;

    /**
     * 地址信息（默认地址）
     */
    private String province;
    private String city;
    private String district;
    private String detailAddress;

    /**
     * 是否设为默认地址
     */
    private Boolean defaultAddress;
}

