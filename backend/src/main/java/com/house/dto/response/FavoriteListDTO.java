package com.house.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class FavoriteListDTO {

    private Long id;
    private Long houseId;
    private LocalDateTime createTime;
    private String title;
    private Integer listingType;
    private String province;
    private String city;
    private String district;
    private String address;
    private BigDecimal price;
    private String priceUnit;
    private Long ownerId;
}
