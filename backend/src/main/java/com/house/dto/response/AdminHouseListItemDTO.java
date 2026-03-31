package com.house.dto.response;

import lombok.Data;

/**
 * 管理员房源审核列表项（包含房东身份证号用于展示）。
 */
@Data
public class AdminHouseListItemDTO {
    private Long id;
    private Long houseId;
    private String ownerUsername;
    private Integer listingType;
    private Integer status;
}

