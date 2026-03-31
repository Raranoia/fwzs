package com.house.dto.response;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class DashboardDataDTO {

    private long userCount;
    private long customerCount;
    private long landlordCount;
    private long adminCount;

    private long houseCount;
    private long pendingCount;
    private long onShelfCount;
    private long offShelfCount;
    private long orderCount;
    private long rentOrderCount;
    private long saleOrderCount;

    private long paidOrderCount;
    private BigDecimal rentDealAmount;
    private BigDecimal saleDealAmount;

    private BigDecimal avgRentPrice;
    private BigDecimal avgSalePrice;
}

