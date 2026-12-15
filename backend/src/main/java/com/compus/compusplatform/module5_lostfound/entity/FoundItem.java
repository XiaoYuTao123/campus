package com.compus.compusplatform.module5_lostfound.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("found_item")
public class FoundItem {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;    //找到失物者
    private String title;
    private String description;
    private String category;
    private String foundLocation;
    private LocalDateTime foundTime;
    private String image;
    private String status;
    private String contactInfo;
    private LocalDateTime createTime;
    @TableField(exist = false)
    private String userName;
}
