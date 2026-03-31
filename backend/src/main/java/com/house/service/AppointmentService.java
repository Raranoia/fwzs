package com.house.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.house.dao.entity.Appointment;
import com.house.dto.request.AppointmentRequest;
import com.house.dto.response.AppointmentListDTO;

public interface AppointmentService {

    Long makeAppointment(AppointmentRequest request, Long userId);

    IPage<AppointmentListDTO> listUserAppointments(Long userId, int pageNo, int pageSize);

    void cancelAppointment(Long appointmentId, Long userId);

    void acceptAppointment(Long appointmentId, Long ownerId);

    void rejectAppointment(Long appointmentId, Long ownerId);

    void deleteAppointment(Long appointmentId, Long userId);
}

