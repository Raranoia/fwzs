package com.house.dao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("house_image")
public class HouseImage {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long houseId;
    private String imageUrl;
    private Integer isMain;
    private Integer sortOrder;
}

