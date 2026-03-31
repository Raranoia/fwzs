package com.house.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.house.common.response.ApiResponse;
import com.house.dao.entity.User;
import com.house.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ApiResponse<IPage<User>> list(@RequestParam(defaultValue = "1") int pageNo,
                                         @RequestParam(defaultValue = "10") int pageSize,
                                         @RequestParam(required = false) Integer role,
                                         @RequestParam(required = false) Integer status) {
        return ApiResponse.success(userService.adminListUsers(pageNo, pageSize, role, status));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{id}/status")
    public ApiResponse<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        userService.updateStatus(id, status);
        return ApiResponse.success();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{id}/role")
    public ApiResponse<Void> updateRole(@PathVariable Long id, @RequestParam Integer role) {
        userService.updateRole(id, role);
        return ApiResponse.success();
    }
}