package com.house.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.house.common.response.ApiResponse;
import com.house.dao.entity.Order;
import com.house.dto.response.CreateOrderResponse;
import com.house.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ApiResponse<CreateOrderResponse> create(@RequestParam Long houseId,
                                                   @RequestParam Integer orderType,
                                                   HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        CreateOrderResponse res = orderService.createOrder(houseId, orderType, userId);
        return ApiResponse.success(res);
    }

    @GetMapping("/my")
    public ApiResponse<IPage<Order>> myOrders(@RequestParam(defaultValue = "1") int pageNo,
                                              @RequestParam(defaultValue = "10") int pageSize,
                                              HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        IPage<Order> page = orderService.listUserOrders(userId, pageNo, pageSize);
        return ApiResponse.success(page);
    }

    @GetMapping("/{id}")
    public ApiResponse<Order> detail(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        return ApiResponse.success(orderService.getOrderDetail(id, userId));
    }
}

