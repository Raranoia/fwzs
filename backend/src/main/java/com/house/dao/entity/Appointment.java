package com.house.dao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("appointment")
public class Appointment {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long houseId;
    private LocalDateTime appointmentTime;
    private String userPhone;
    private String ownerPhone;
    private Integer status;
    private LocalDateTime createTime;
}

