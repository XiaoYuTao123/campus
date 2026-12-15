package com.compus.compusplatform.module6_course.entity;


import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("review_vote")
public class ReviewVote {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long reviewId;
    private String type;
    private LocalDateTime createTime;
}
