package com.compus.compusplatform.module2_food.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("menu_item")
public class MenuItem {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;
    private String category;
    private BigDecimal price;
    private String image;
    private String description;
    private Integer salesCount;
    private Double rating;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
