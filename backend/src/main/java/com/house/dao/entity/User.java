package com.house.dao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user")
public class User {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String username;
    private String password;
    private String phone;
    private String email;
    private String nickname;
    private String realName;
    private String idCard;
    private Integer role;
    private Integer status;
    private LocalDateTime registerTime;
    private LocalDateTime lastLoginTime;
}

