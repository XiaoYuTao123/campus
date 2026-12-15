package com.compus.compusplatform.module5_lostfound.controller;

import com.compus.compusplatform.common.JwtUtil;
import com.compus.compusplatform.common.PageResult;
import com.compus.compusplatform.common.Result;
import com.compus.compusplatform.module5_lostfound.entity.FoundItem;
import com.compus.compusplatform.module5_lostfound.entity.LostItem;
import com.compus.compusplatform.module5_lostfound.service.LostFoundService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/lost-found")
public class LostFoundController {
    private final LostFoundService lostFoundService;
    private final JwtUtil jwtUtil;

    public LostFoundController(LostFoundService s, JwtUtil j) {
        this.lostFoundService = s;
        this.jwtUtil = j;
    }

    private Long uid(String a) {
        return jwtUtil.getUserId(a.substring(7));
    }

    @PostMapping("/lost")
    public Result<LostItem> pubLost(@RequestBody LostItem i, @RequestHeader("Authorization") String a) {
        return Result.ok(lostFoundService.publishLost(uid(a), i));
    }

    @PostMapping("/found")
    public Result<FoundItem> pubFound(@RequestBody FoundItem i, @RequestHeader("Authorization") String a) {
        return Result.ok(lostFoundService.publishFound(uid(a), i));
    }

    @GetMapping("/lost")
    public Result<PageResult<LostItem>> lstL(@RequestParam(defaultValue = "1") int p, @RequestParam(required = false) String c, @RequestParam(required = false) String k) {
        return Result.ok(lostFoundService.listLost(p, c, k));
    }

    @GetMapping("/found")
    public Result<PageResult<FoundItem>> lstF(@RequestParam(defaultValue = "1") int p, @RequestParam(required = false) String c, @RequestParam(required = false) String k) {
        return Result.ok(lostFoundService.listFound(p, c, k));
    }

    @GetMapping("/lost/{id}")
    public Result<LostItem> dl(@PathVariable Long id) {
        return Result.ok(lostFoundService.getLostDetail(id));
    }

    @GetMapping("/found/{id}")
    public Result<FoundItem> df(@PathVariable Long id) {
        return Result.ok(lostFoundService.getFoundDetail(id));
    }

    @GetMapping("/match/{lostId}")
    public Result<?> match(@PathVariable Long lostId) {
        return Result.ok(lostFoundService.matchLost(lostId));
    }

    @GetMapping("/match-found/{foundId}")
    public Result<?> matchFound(@PathVariable Long foundId) {
        return Result.ok(lostFoundService.matchFound(foundId));
    }

    @PostMapping("/confirm/{id}")
    public Result<?> confirm(@PathVariable Long id, @RequestParam String type) {
        lostFoundService.confirmReturn(id, type);
        return Result.ok();
    }

    @PutMapping("/lost/{id}")
    public Result<?> editLost(@PathVariable Long id, @RequestBody LostItem i, @RequestHeader("Authorization") String a) {
        lostFoundService.updateLost(uid(a), id, i);
        return Result.ok();
    }

    @PutMapping("/found/{id}")
    public Result<?> editFound(@PathVariable Long id, @RequestBody FoundItem i, @RequestHeader("Authorization") String a) {
        lostFoundService.updateFound(uid(a), id, i);
        return Result.ok();
    }

    @DeleteMapping("/lost/{id}")
    public Result<?> delLost(@PathVariable Long id, @RequestHeader("Authorization") String a) {
        lostFoundService.deleteLost(uid(a), id);
        return Result.ok();
    }

    @DeleteMapping("/found/{id}")
    public Result<?> delFound(@PathVariable Long id, @RequestHeader("Authorization") String a) {
        lostFoundService.deleteFound(uid(a), id);
        return Result.ok();
    }

    @PostMapping("/claim/{foundItemId}")
    public Result<?> claim(@PathVariable Long foundItemId, @RequestHeader("Authorization") String a) {
        return Result.ok(lostFoundService.sendClaimRequest(uid(a), foundItemId));
    }

    @GetMapping("/my-claims")
    public Result<?> myClaims(@RequestHeader("Authorization") String a) {
        return Result.ok(lostFoundService.listMyClaimRequests(uid(a)));
    }

    @PostMapping("/claim/{id}/approve")
    public Result<?> approveClaim(@PathVariable Long id, @RequestHeader("Authorization") String a) {
        lostFoundService.approveClaim(uid(a), id);
        return Result.ok();
    }

    @PostMapping("/claim/{id}/reject")
    public Result<?> rejectClaim(@PathVariable Long id, @RequestHeader("Authorization") String a) {
        lostFoundService.rejectClaim(uid(a), id);
        return Result.ok();
    }
}
