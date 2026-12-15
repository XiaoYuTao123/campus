package com.compus.compusplatform.module2_food.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("food_order")
public class FoodOrder {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private BigDecimal totalPrice;
    private String status;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime payTime;

    @TableField(exist = false)
    private String itemName;
}
