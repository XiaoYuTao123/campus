package com.compus.compusplatform.module10_qa.entity;


import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("qa_question")
public class QaQuestion {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String content;
    private String intent;
    private String entities;
    private String status;
    private LocalDateTime createTime;
}
