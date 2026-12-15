package com.compus.compusplatform.module10_qa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("knowledge_base")
public class KnowledgeBase {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String content;
    private String category;
    private String keywords;
    private Integer priority;
    private Integer viewCount;
    private LocalDateTime createTime;
}
