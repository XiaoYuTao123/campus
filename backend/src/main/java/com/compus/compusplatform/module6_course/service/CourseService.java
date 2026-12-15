package com.compus.compusplatform.module6_course.service;

import com.compus.compusplatform.common.PageResult;
import com.compus.compusplatform.module6_course.entity.Course;
import com.compus.compusplatform.module6_course.entity.CourseReview;

public interface CourseService {
    PageResult<Course> searchCourses(int p, String k);

    Course getCourseDetail(Long id);

    PageResult<CourseReview> listReviews(Long id, int p);

    CourseReview addReview(Long uid, Long id, Integer rating, String content);

    void likeReview(Long uid, Long id);

    void dislikeReview(Long uid, Long id);
}
