package com.house.dto.response;

import com.house.dao.entity.HouseImage;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class HouseDetailDTO {

    private Long id;
    private String title;
    private String description;
    private Integer listingType;
    private String houseType;
    private BigDecimal area;
    private String province;
    private String city;
    private String district;
    private String address;
    private BigDecimal price;
    private String priceUnit;
    private String paymentMethod;
    private Integer status;
    private Long ownerId;
    private Integer collectCount;

    // 标签/扩展信息
    private String rentMode;
    private String decoration;
    private String floorLevel;
    private String orientation;
    private String amenities;

    private LocalDateTime createTime;
    private List<HouseImage> images;
}

