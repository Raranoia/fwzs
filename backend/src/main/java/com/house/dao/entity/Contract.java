package com.house.dao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("contract")
public class Contract {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String contractNo;
    private Long orderId;
    private Long landlordId;
    private Long tenantId;
    private Long houseId;
    /**
     * 合同类型：1-租赁，2-买卖
     */
    private Integer contractType;
    /**
     * 甲方（房东）信息
     */
    private String landlordName;
    private String landlordIdCard;
    private String landlordPhone;
    private String landlordAddress;
    /**
     * 乙方（租客/买家）信息
     */
    private String tenantName;
    private String tenantIdCard;
    private String tenantPhone;
    private String tenantAddress;
    /**
     * 房屋信息
     */
    private String houseFullAddress;
    private BigDecimal houseArea;
    /**
     * 租赁合同字段
     */
    private LocalDate rentStartDate;
    private LocalDate rentEndDate;
    /**
     * 租期（月）
     */
    private Integer rentMonths;
    /**
     * 租金总额
     */
    private BigDecimal rentAmount;
    /**
     * 买卖合同字段：成交价
     */
    private BigDecimal salePrice;
    /**
     * 交易日期（合同完成时间）
     */
    private LocalDate transactionDate;
    /**
     * 合同状态：0-草稿，1-待签署，2-已完成，3-已终止
     */
    private Integer contractStatus;
    /**
     * 双方是否已完成编辑
     */
    private Boolean landlordEdited;
    private Boolean tenantEdited;
    /**
     * 签署时间与文件
     */
    private LocalDateTime landlordSignTime;
    private LocalDateTime tenantSignTime;
    private String contractFileUrl;
    private LocalDateTime createTime;
}

