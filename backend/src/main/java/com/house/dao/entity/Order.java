package com.house.dao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("`order`")
public class Order {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private Long userId;
    private Long houseId;
    private Integer orderType;
    private BigDecimal totalAmount;
    private Integer paymentStatus;
    private LocalDateTime paymentTime;
    private String transactionNo;
    private LocalDateTime createTime;
}

