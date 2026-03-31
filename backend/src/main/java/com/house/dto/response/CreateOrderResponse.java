package com.house.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 下单后返回：订单与合同 ID。
 */
@Data
@AllArgsConstructor
public class CreateOrderResponse {
    private Long orderId;
    private Long contractId;
}

