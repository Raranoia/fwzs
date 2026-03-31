package com.house.controller;

import com.house.common.response.ApiResponse;
import com.house.dto.response.DashboardDataDTO;
import com.house.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/overview")
    public ApiResponse<DashboardDataDTO> overview() {
        return ApiResponse.success(dashboardService.overview());
    }
}

