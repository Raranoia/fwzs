package com.house.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.house.dao.entity.Order;
import com.house.dto.response.CreateOrderResponse;

public interface OrderService {

    CreateOrderResponse createOrder(Long houseId, Integer orderType, Long userId);

    IPage<Order> listUserOrders(Long userId, int pageNo, int pageSize);

    Order getOrderDetail(Long orderId, Long userId);
}

