package com.house.dao.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("house")
public class House {

    @TableId(type = IdType.AUTO)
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
    /**
     * 租房方式：整租/合租（租赁专有）
     */
    private String rentMode;
    /**
     * 装修：毛胚/已装修/精修（售卖专有）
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
     * 其他标签：逗号分隔，如 独卫,近地铁,带阳台,自定义
     */
    private String amenities;
    private Integer status;
    private Long ownerId;
    private Integer collectCount;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    /**
     * 列表展示用：主图 URL（不落库）
     */
    @TableField(exist = false)
    private String mainImageUrl;
}

