package com.house.dao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("house_audit")
public class HouseAudit {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long houseId;
    private Long auditorId;
    private Integer auditStatus;
    private String auditComment;
    private LocalDateTime auditTime;
}

