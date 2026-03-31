package com.house.dto.request;

import lombok.Data;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Data
public class AppointmentRequest {

    @NotNull(message = "房源ID不能为空")
    private Long houseId;

    @NotNull(message = "预约时间不能为空")
    @Future(message = "预约时间必须是将来时间")
    private LocalDateTime appointmentTime;
}

