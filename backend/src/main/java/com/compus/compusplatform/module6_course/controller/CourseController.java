package com.compus.compusplatform.module6_course.controller;

import com.compus.compusplatform.common.JwtUtil;
import com.compus.compusplatform.common.PageResult;
import com.compus.compusplatform.common.Result;
import com.compus.compusplatform.module6_course.entity.Course;
import com.compus.compusplatform.module6_course.entity.CourseReview;
import com.compus.compusplatform.module6_course.service.CourseService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/course")
public class CourseController {
    private final CourseService courseService;
    private final JwtUtil jwtUtil;

    public CourseController(CourseService s, JwtUtil j) {
        this.courseService = s;
        this.jwtUtil = j;
    }

    private Long uid(String a) {
        return jwtUtil.getUserId(a.substring(7));
    }

    @GetMapping("/search")
    public Result<PageResult<Course>> search(@RequestParam(defaultValue = "1") int p, @RequestParam(required = false) String k) {
        return Result.ok(courseService.searchCourses(p, k));
    }

    @GetMapping("/{id}")
    public Result<Course> detail(@PathVariable Long id) {
        return Result.ok(courseService.getCourseDetail(id));
    }

    @GetMapping("/{id}/reviews")
    public Result<PageResult<CourseReview>> reviews(@PathVariable Long id, @RequestParam(defaultValue = "1") int p) {
        return Result.ok(courseService.listReviews(id, p));
    }

    @PostMapping("/{id}/review")
    public Result<CourseReview> addReview(@PathVariable Long id, @RequestBody Map<String, Object> b, @RequestHeader("Authorization") String a) {
        return Result.ok(courseService.addReview(uid(a), id, Integer.valueOf(b.get("rating").toString()), (String) b.getOrDefault("content", "")));
    }

    @PostMapping("/review/{id}/like")
    public Result<?> like(@PathVariable Long id, @RequestHeader("Authorization") String a) {
        courseService.likeReview(uid(a), id);
        return Result.ok();
    }

    @PostMapping("/review/{id}/dislike")
    public Result<?> dislike(@PathVariable Long id, @RequestHeader("Authorization") String a) {
        courseService.dislikeReview(uid(a), id);
        return Result.ok();
    }
}

