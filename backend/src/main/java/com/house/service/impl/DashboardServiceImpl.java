package com.house.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.house.dao.entity.House;
import com.house.dao.entity.Order;
import com.house.dao.entity.User;
import com.house.dao.mapper.HouseMapper;
import com.house.dao.mapper.OrderMapper;
import com.house.dao.mapper.UserMapper;
import com.house.common.constant.HouseStatus;
import com.house.common.constant.OrderStatus;
import com.house.dto.response.DashboardDataDTO;
import com.house.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final UserMapper userMapper;
    private final HouseMapper houseMapper;
    private final OrderMapper orderMapper;

    @Override
    public DashboardDataDTO overview() {
        DashboardDataDTO dto = new DashboardDataDTO();
        dto.setUserCount(userMapper.selectCount(null));
        dto.setCustomerCount(userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getRole, 0)));
        dto.setLandlordCount(userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getRole, 1)));
        dto.setAdminCount(userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getRole, 2)));
        dto.setHouseCount(houseMapper.selectCount(null));
        dto.setPendingCount(houseMapper.selectCount(new LambdaQueryWrapper<House>().eq(House::getStatus, HouseStatus.PENDING)));
        dto.setOnShelfCount(houseMapper.selectCount(new LambdaQueryWrapper<House>().eq(House::getStatus, HouseStatus.ON_SHELF)));
        dto.setOffShelfCount(houseMapper.selectCount(new LambdaQueryWrapper<House>().eq(House::getStatus, HouseStatus.OFF_SHELF)));
        dto.setOrderCount(orderMapper.selectCount(null));
        dto.setRentOrderCount(orderMapper.selectCount(new LambdaQueryWrapper<Order>().eq(Order::getOrderType, 1)));
        dto.setSaleOrderCount(orderMapper.selectCount(new LambdaQueryWrapper<Order>().eq(Order::getOrderType, 2)));

        dto.setPaidOrderCount(orderMapper.selectCount(new LambdaQueryWrapper<Order>().eq(Order::getPaymentStatus, OrderStatus.PAID)));
        dto.setRentDealAmount(sumOrderAmount(1));
        dto.setSaleDealAmount(sumOrderAmount(2));

        dto.setAvgRentPrice(avgHousePrice(1));
        dto.setAvgSalePrice(avgHousePrice(2));
        return dto;
    }

    private BigDecimal sumOrderAmount(int orderType) {
        QueryWrapper<Order> qw = new QueryWrapper<>();
        qw.select("COALESCE(SUM(total_amount),0) as total");
        qw.eq("order_type", orderType);
        qw.eq("payment_status", OrderStatus.PAID);
        Map<String, Object> m = orderMapper.selectMaps(qw).stream().findFirst().orElse(null);
        Object v = m == null ? null : m.get("total");
        if (v == null) return BigDecimal.ZERO;
        if (v instanceof BigDecimal bd) return bd;
        return new BigDecimal(String.valueOf(v));
    }

    private BigDecimal avgHousePrice(int listingType) {
        QueryWrapper<House> qw = new QueryWrapper<>();
        qw.select("COALESCE(AVG(price),0) as avgPrice");
        qw.eq("listing_type", listingType);
        Map<String, Object> m = houseMapper.selectMaps(qw).stream().findFirst().orElse(null);
        Object v = m == null ? null : (m.get("avgPrice") != null ? m.get("avgPrice") : m.get("avgprice"));
        if (v == null) return BigDecimal.ZERO;
        if (v instanceof BigDecimal bd) return bd;
        return new BigDecimal(String.valueOf(v));
    }
}

