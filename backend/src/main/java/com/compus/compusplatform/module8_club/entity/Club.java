package com.compus.compusplatform.module8_club.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("club")
public class Club {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String description;
    private Long adminId;
    private String category;
    private String logo;
    private Integer memberCount;
    private String status;
    private LocalDateTime createTime;
}
