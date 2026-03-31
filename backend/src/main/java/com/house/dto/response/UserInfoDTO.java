package com.house.dto.response;

import lombok.Data;

@Data
public class UserInfoDTO {

    private Long id;
    private String username;
    private String nickname;
    private String phone;
    private String email;
    private Integer role;

    private String realName;
    private String idCard;

    // 默认地址
    private String province;
    private String city;
    private String district;
    private String detailAddress;
    private Integer defaultAddress;
}

