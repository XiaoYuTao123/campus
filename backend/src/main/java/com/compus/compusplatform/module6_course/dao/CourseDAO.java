package com.compus.compusplatform.module6_course.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.compus.compusplatform.module6_course.entity.Course;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CourseDAO extends BaseMapper<Course> {
}
