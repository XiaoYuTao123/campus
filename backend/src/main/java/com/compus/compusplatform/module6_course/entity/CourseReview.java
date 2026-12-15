package com.compus.compusplatform.module6_course.entity;


import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("course_review")
public class CourseReview {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long courseId;
    private Long userId;
    private Integer rating;
    private String content;
    private Integer likeCount;
    private Integer dislikeCount;
    private String status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

