package com.house.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.house.common.response.ApiResponse;
import com.house.dto.response.AppointmentListDTO;
import com.house.dto.request.AppointmentRequest;
import com.house.service.AppointmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/appointments")
@Validated
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;

    @PostMapping
    public ApiResponse<Long> make(@Valid @RequestBody AppointmentRequest request,
                                  HttpServletRequest httpServletRequest) {
        Long userId = (Long) httpServletRequest.getAttribute("currentUserId");
        Long id = appointmentService.makeAppointment(request, userId);
        return ApiResponse.success(id);
    }

    @GetMapping("/my")
    public ApiResponse<IPage<AppointmentListDTO>> myAppointments(@RequestParam(defaultValue = "1") int pageNo,
                                                          @RequestParam(defaultValue = "10") int pageSize,
                                                          HttpServletRequest httpServletRequest) {
        Long userId = (Long) httpServletRequest.getAttribute("currentUserId");
        IPage<AppointmentListDTO> page = appointmentService.listUserAppointments(userId, pageNo, pageSize);
        return ApiResponse.success(page);
    }

    @PostMapping("/{id}/cancel")
    public ApiResponse<Void> cancel(@PathVariable Long id,
                                    HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        appointmentService.cancelAppointment(id, userId);
        return ApiResponse.success();
    }

    @PostMapping("/{id}/accept")
    public ApiResponse<Void> accept(@PathVariable Long id,
                                    HttpServletRequest request) {
        Long ownerId = (Long) request.getAttribute("currentUserId");
        appointmentService.acceptAppointment(id, ownerId);
        return ApiResponse.success();
    }

    @PostMapping("/{id}/reject")
    public ApiResponse<Void> reject(@PathVariable Long id,
                                    HttpServletRequest request) {
        Long ownerId = (Long) request.getAttribute("currentUserId");
        appointmentService.rejectAppointment(id, ownerId);
        return ApiResponse.success();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        appointmentService.deleteAppointment(id, userId);
        return ApiResponse.success();
    }
}

