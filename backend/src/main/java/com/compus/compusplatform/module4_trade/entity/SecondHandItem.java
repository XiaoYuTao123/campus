package com.compus.compusplatform.module4_trade.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("second_hand_item")
public class SecondHandItem {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long sellerId;
    private String title;
    private String description;
    private String category;
    private BigDecimal price;
    private String images;
    private String itemCondition;
    private String status;
    private Integer viewCount;
    private LocalDateTime createTime;

    @TableField(exist = false)
    private String sellerName;
}
