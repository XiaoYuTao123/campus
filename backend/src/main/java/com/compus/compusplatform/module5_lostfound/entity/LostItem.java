package com.compus.compusplatform.module5_lostfound.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("lost_item")
public class LostItem {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;    //失物认领者
    private String title;
    private String description;
    private String category;
    private String lostLocation;
    private LocalDateTime lostTime;
    private String image;
    private String status;
    private String contactInfo;
    private LocalDateTime createTime;
    @TableField(exist = false)
    private String userName;

    public static interface LostFoundService {
    }
}
