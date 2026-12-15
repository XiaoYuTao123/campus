package com.compus.compusplatform.module9_admin.controller;

import com.compus.compusplatform.common.JwtUtil;
import com.compus.compusplatform.common.PageResult;
import com.compus.compusplatform.common.Result;
import com.compus.compusplatform.module1_user.entity.User;
import com.compus.compusplatform.module6_course.entity.CourseReview;
import com.compus.compusplatform.module9_admin.entity.Announcement;
import com.compus.compusplatform.module9_admin.service.AdminService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService service;
    private final JwtUtil jwtUtil;

    public AdminController(AdminService service, JwtUtil jwtUtil) {
        this.service = service;
        this.jwtUtil = jwtUtil;
    }

    @GetMapping("/users")
    public Result<PageResult<User>> users(@RequestParam(defaultValue = "1") int page, @RequestParam(required = false) String keyword) {
        return Result.ok(service.listUsers(page, keyword));
    }

    @PostMapping("/user/{id}/toggle")
    public Result<?> toggleUser(@PathVariable Long id) {
        service.toggleUserStatus(id);
        return Result.ok();
    }

    @GetMapping("/reviews")
    public Result<PageResult<CourseReview>> pendingReviews(@RequestParam(defaultValue = "1") int page) {
        return Result.ok(service.listPendingReviews(page));
    }

    @PostMapping("/review/{id}/approve")
    public Result<?> approveReview(@PathVariable Long id) {
        service.approveReview(id);
        return Result.ok();
    }

    @PostMapping("/review/{id}/reject")
    public Result<?> rejectReview(@PathVariable Long id, @RequestBody Map<String, String> body) {
        service.rejectReview(id, body.getOrDefault("reason", "违规内容"));
        return Result.ok();
    }

    @GetMapping("/announcements")
    public Result<PageResult<Announcement>> announcements(@RequestParam(defaultValue = "1") int page) {
        return Result.ok(service.listAnnouncements(page));
    }

    @PostMapping("/announcement")
    public Result<Announcement> publishAnnouncement(@RequestBody Announcement ann, @RequestHeader("Authorization") String auth) {
        Long adminId = jwtUtil.getUserId(auth.substring(7));
        return Result.ok(service.publishAnnouncement(adminId, ann));
    }

    @PutMapping("/announcement/{id}")
    public Result<?> updateAnnouncement(@PathVariable Long id, @RequestBody Announcement ann) {
        service.updateAnnouncement(id, ann);
        return Result.ok();
    }

    @DeleteMapping("/announcement/{id}")
    public Result<?> deleteAnnouncement(@PathVariable Long id) {
        service.deleteAnnouncement(id);
        return Result.ok();
    }

    @GetMapping("/statistics")
    public Result<?> statistics() {
        return Result.ok(service.getStatistics());
    }
}
