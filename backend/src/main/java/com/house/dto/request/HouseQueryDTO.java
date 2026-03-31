package com.house.dto.request;

import lombok.Data;

@Data
public class HouseQueryDTO {

    /**
     * 1-租赁,2-售卖
     */
    private Integer listingType;
    private String keyword;
    private String province;
    private String city;
    private String district;
    private String houseType;
    private Double minArea;
    private Double maxArea;
    private Double minPrice;
    private Double maxPrice;

    /**
     * 租赁筛选：整租/合租
     */
    private String rentMode;
    /**
     * 售卖筛选：毛胚/已装修/精修
     */
    private String decoration;
    /**
     * 楼层：高/中/低
     */
    private String floorLevel;
    /**
     * 朝向：东/南/西/北
     */
    private String orientation;
    /**
     * 其他：逗号分隔，如 独卫,近地铁,带阳台
     */
    private String amenities;

    private Integer pageNo = 1;
    private Integer pageSize = 10;
}

