package com.compus.compusplatform.module10_qa.entity;


import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("qa_answer")
public class QaAnswer {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long questionId;
    private String content;
    private String source;
    private Long kbEntryId;
    private Double confidence;
    private Integer rating;
    @TableField(exist = false)
    private String question;
    private String status;
    private LocalDateTime createTime;
}

