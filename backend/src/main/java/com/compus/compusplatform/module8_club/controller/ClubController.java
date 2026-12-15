package com.compus.compusplatform.module8_club.controller;


import com.compus.compusplatform.common.JwtUtil;
import com.compus.compusplatform.common.PageResult;
import com.compus.compusplatform.common.Result;
import com.compus.compusplatform.module8_club.entity.Activity;
import com.compus.compusplatform.module8_club.entity.Club;
import com.compus.compusplatform.module8_club.service.ClubService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/club")
public class ClubController {
    private final ClubService clubService;
    private final JwtUtil jwtUtil;

    public ClubController(ClubService s, JwtUtil j) {
        this.clubService = s;
        this.jwtUtil = j;
    }

    private Long uid(String a) {
        return jwtUtil.getUserId(a.substring(7));
    }

    private String role(String a) {
        return jwtUtil.getRole(a.substring(7));
    }

    private boolean isAdmin(String a) {
        return "admin".equals(role(a));
    }


    @GetMapping("/my")
    public Result<?> myClubs(@RequestHeader("Authorization") String a) {
        return Result.ok(clubService.listMyClubs(uid(a)));
    }

    @GetMapping("/my-memberships")
    public Result<?> myMemberships(@RequestHeader("Authorization") String a) {
        return Result.ok(clubService.listMyMemberships(uid(a)));
    }

    @GetMapping("/list")
    public Result<PageResult<Club>> list(@RequestParam(defaultValue = "1") int page, @RequestParam(required = false) String keyword) {
        return Result.ok(clubService.listClubs(page, keyword));
    }

    @GetMapping("/{id}")
    public Result<Club> detail(@PathVariable Long id) {
        return Result.ok(clubService.getClubDetail(id));
    }

    // 创建社团申请(仅club_admin)
    @PostMapping("/apply")
    public Result<Club> applyCreate(@RequestBody Club c, @RequestHeader("Authorization") String a) {
        return Result.ok(clubService.applyCreateClub(uid(a), c));
    }

    // admin审批社团
    @GetMapping("/pending")
    public Result<?> pendingClubs() {
        return Result.ok(clubService.listPendingClubs());
    }

    @PostMapping("/{id}/approve-club")
    public Result<?> approveClub(@PathVariable Long id) {
        clubService.approveClub(id);
        return Result.ok();
    }

    @PostMapping("/{id}/reject-club")
    public Result<?> rejectClub(@PathVariable Long id) {
        clubService.rejectClub(id);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<?> deleteClub(@PathVariable Long id, @RequestHeader("Authorization") String a) {
        clubService.deleteClub(uid(a), id, isAdmin(a));
        return Result.ok();
    }

    // 加入/退出
    @PostMapping("/{id}/join")
    public Result<?> join(@PathVariable Long id, @RequestHeader("Authorization") String a) {
        clubService.applyJoin(uid(a), id);
        return Result.ok();
    }

    @PostMapping("/{id}/leave")
    public Result<?> leave(@PathVariable Long id, @RequestHeader("Authorization") String a) {
        clubService.leaveClub(uid(a), id);
        return Result.ok();
    }

    // 编辑社团描述
    @PutMapping("/{id}")
    public Result<?> updateClub(@PathVariable Long id, @RequestBody Map<String, String> b, @RequestHeader("Authorization") String a) {
        clubService.updateClubDesc(uid(a), id, b.get("description"), b.get("logo"), isAdmin(a));
        return Result.ok();
    }

    // 活动
    @GetMapping("/{id}/activities")
    public Result<PageResult<Activity>> acts(@PathVariable Long id, @RequestParam(defaultValue = "1") int p) {
        return Result.ok(clubService.listActivities(id, p));
    }

    @PostMapping("/{id}/activity")
    public Result<Activity> createAct(@PathVariable Long id, @RequestBody Activity a, @RequestHeader("Authorization") String auth) {
        return Result.ok(clubService.createActivity(uid(auth), id, a, isAdmin(auth)));
    }

    @PutMapping("/{id}/activity/{actId}")
    public Result<?> editAct(@PathVariable Long id, @PathVariable Long actId, @RequestBody Activity a, @RequestHeader("Authorization") String auth) {
        clubService.updateActivity(uid(auth), id, actId, a, isAdmin(auth));
        return Result.ok();
    }

    @PostMapping("/{id}/activity/{actId}/cancel")
    public Result<?> cancelAct(@PathVariable Long id, @PathVariable Long actId, @RequestHeader("Authorization") String a) {
        clubService.cancelActivity(uid(a), id, actId, isAdmin(a));
        return Result.ok();
    }

    @PostMapping("/activity/{id}/signup")
    public Result<?> signup(@PathVariable Long id, @RequestHeader("Authorization") String a) {
        clubService.signup(uid(a), id);
        return Result.ok();
    }

    @PostMapping("/activity/{id}/checkin")
    public Result<?> checkin(@PathVariable Long id, @RequestBody Map<String, String> b, @RequestHeader("Authorization") String a) {
        clubService.checkIn(uid(a), id, b.get("code"));
        return Result.ok();
    }

    @GetMapping("/activity/{id}/checkins")
    public Result<?> checkins(@PathVariable Long id, @RequestHeader("Authorization") String a) {
        return Result.ok(clubService.listCheckins(id, uid(a), isAdmin(a)));
    }

    // 我的活动(跨社团)
    @GetMapping("/my-activities")
    public Result<?> myActs(@RequestHeader("Authorization") String a) {
        return Result.ok(clubService.myActivities(uid(a)));
    }

    // 社团动态
    @PostMapping("/{id}/post")
    public Result<?> addPost(@PathVariable Long id, @RequestBody Map<String, String> b, @RequestHeader("Authorization") String a) {
        return Result.ok(clubService.addPost(uid(a), id, b.get("content"), isAdmin(a)));
    }

    @GetMapping("/{id}/posts")
    public Result<?> posts(@PathVariable Long id) {
        return Result.ok(clubService.listPosts(id));
    }

    // 成员管理
    @GetMapping("/{id}/members")
    public Result<?> members(@PathVariable Long id) {
        return Result.ok(clubService.listMembers(id));
    }

    @GetMapping("/{id}/applications")
    public Result<?> applications(@PathVariable Long id, @RequestHeader("Authorization") String a) {
        return Result.ok(clubService.listApplications(id, uid(a), isAdmin(a)));
    }

    @PostMapping("/application/{id}/approve")
    public Result<?> approve(@PathVariable Long id, @RequestHeader("Authorization") String a) {
        clubService.approveApplication(uid(a), id, isAdmin(a));
        return Result.ok();
    }

    @PostMapping("/application/{id}/reject")
    public Result<?> reject(@PathVariable Long id, @RequestHeader("Authorization") String a) {
        clubService.rejectApplication(uid(a), id, isAdmin(a));
        return Result.ok();
    }
}

