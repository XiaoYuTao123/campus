package com.compus.compusplatform.module6_course.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("course")
public class Course {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String teacher;
    private String department;
    private String category;
    private Double credits;
    private String description;
    private Double avgRating;
    private Integer reviewCount;
}
