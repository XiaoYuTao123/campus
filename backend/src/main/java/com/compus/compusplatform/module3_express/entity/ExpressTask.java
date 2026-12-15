package com.compus.compusplatform.module3_express.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("express_task")
public class ExpressTask {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long publisherId;
    private Long takerId;
    private String description;
    private String pickupLocation;
    private String destination;
    private String expressCode;
    private BigDecimal reward;
    private LocalDateTime deadline;
    private String status;
    private LocalDateTime createTime;
}
