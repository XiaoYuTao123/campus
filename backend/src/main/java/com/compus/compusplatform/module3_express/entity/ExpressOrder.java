package com.compus.compusplatform.module3_express.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("express_order")
public class ExpressOrder {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long taskId;
    private Long takerId;
    private String pickupPhoto;
    private String status;
    private LocalDateTime acceptTime;
    private LocalDateTime pickupTime;
    private LocalDateTime deliverTime;
    private Integer rating;
    private String comment;
}
