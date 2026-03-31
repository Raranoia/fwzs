package com.house.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.house.common.constant.OrderStatus;
import com.house.common.exception.BusinessException;
import com.house.dao.entity.House;
import com.house.dao.entity.Order;
import com.house.dao.mapper.HouseMapper;
import com.house.dao.mapper.OrderMapper;
import com.house.dto.response.CreateOrderResponse;
import com.house.service.ContractService;
import com.house.service.MessageService;
import com.house.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;
    private final HouseMapper houseMapper;
    private final ContractService contractService;
    private final MessageService messageService;

    @Override
    @Transactional
    public CreateOrderResponse createOrder(Long houseId, Integer orderType, Long userId) {
        if (userId == null) {
            throw new BusinessException("未登录");
        }
        House house = houseMapper.selectById(houseId);
        if (house == null) {
            throw new BusinessException("房源不存在");
        }
        Order order = new Order();
        order.setOrderNo(UUID.randomUUID().toString().replace("-", ""));
        order.setUserId(userId);
        order.setHouseId(houseId);
        order.setOrderType(orderType);
        order.setTotalAmount(house.getPrice() != null ? house.getPrice() : BigDecimal.ZERO);
        order.setPaymentStatus(OrderStatus.UNPAID);
        order.setCreateTime(LocalDateTime.now());
        orderMapper.insert(order);

        // 创建对应合同：草稿状态（后续编辑后进入待签署）
        Long contractId = contractService.generateContract(order.getId(), house.getOwnerId(), userId);

        // 通知双方：有新的交易待处理
        String typeName = orderType == 1 ? "租赁" : "购买";
        String title = "交易提醒";
        String houseTitle = house.getTitle() == null ? "" : house.getTitle();
        String content = "房源【" + houseTitle + "】有新的" + typeName + "交易待处理，请及时查看合同并完善信息。";
        // 房东
        if (house.getOwnerId() != null) {
            messageService.sendMessage(house.getOwnerId(), 3, title, content, contractId, "CONTRACT");
        }
        // 下单用户（租客/买家）
        messageService.sendMessage(userId, 3, title, content, contractId, "CONTRACT");

        return new CreateOrderResponse(order.getId(), contractId);
    }

    @Override
    public IPage<Order> listUserOrders(Long userId, int pageNo, int pageSize) {
        if (userId == null) {
            throw new BusinessException("未登录");
        }
        // 房东也需要看到自己房源产生的订单：先查自己发布的房源 ID，再用 in 查询订单
        List<Long> ownedHouseIds = houseMapper.selectList(
                        Wrappers.<House>lambdaQuery()
                                .select(House::getId)
                                .eq(House::getOwnerId, userId))
                .stream().map(House::getId).toList();

        Page<Order> page = new Page<>(pageNo, pageSize);
        var wrapper = Wrappers.<Order>lambdaQuery()
                .and(w -> {
                    w.eq(Order::getUserId, userId);
                    if (!ownedHouseIds.isEmpty()) {
                        w.or().in(Order::getHouseId, ownedHouseIds);
                    }
                })
                .orderByDesc(Order::getCreateTime);
        return orderMapper.selectPage(page, wrapper);
    }

    @Override
    public Order getOrderDetail(Long orderId, Long userId) {
        if (userId == null) {
            throw new BusinessException("未登录");
        }
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        // 权限：下单用户或房东（订单对应房源的 owner）
        House house = houseMapper.selectById(order.getHouseId());
        boolean asBuyer = order.getUserId() != null && order.getUserId().equals(userId);
        boolean asLandlord = house != null && house.getOwnerId() != null && house.getOwnerId().equals(userId);
        if (!asBuyer && !asLandlord) {
            throw new BusinessException("无权查看该订单");
        }
        return order;
    }
}

