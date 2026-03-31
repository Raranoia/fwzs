package com.house.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AppointmentListDTO {

    private Long id;
    private Long userId;
    private Long houseId;
    private Long ownerId;
    private LocalDateTime appointmentTime;
    private Integer status;
    private String userPhone;
    private String ownerPhone;
    private LocalDateTime createTime;
}
