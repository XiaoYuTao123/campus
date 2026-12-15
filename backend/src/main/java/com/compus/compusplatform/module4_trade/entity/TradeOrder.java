package com.compus.compusplatform.module4_trade.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("trade_order")
public class TradeOrder {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long itemId;
    private Long buyerId;
    private Integer quantity;
    private BigDecimal totalPrice;
    private String status;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime confirmTime;

    @TableField(exist = false)
    private String buyerName;

    @TableField(exist = false)
    private String itemTitle;
}

