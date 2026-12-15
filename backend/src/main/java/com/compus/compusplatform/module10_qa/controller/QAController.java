package com.compus.compusplatform.module10_qa.controller;

import com.compus.compusplatform.common.JwtUtil;
import com.compus.compusplatform.common.PageResult;
import com.compus.compusplatform.common.Result;
import com.compus.compusplatform.module10_qa.entity.KnowledgeBase;
import com.compus.compusplatform.module10_qa.entity.QaAnswer;
import com.compus.compusplatform.module10_qa.service.QAService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/qa")
public class QAController {
    private final QAService qaService;
    private final JwtUtil jwtUtil;

    public QAController(QAService s, JwtUtil j) {
        this.qaService = s;
        this.jwtUtil = j;
    }

    private Long uid(String a) {
        return jwtUtil.getUserId(a.substring(7));
    }

    @PostMapping("/ask")
    public Result<QaAnswer> ask(@RequestBody Map<String, String> b, @RequestHeader("Authorization") String a) {
        return Result.ok(qaService.ask(uid(a), b.get("question")));
    }

    @GetMapping("/kb")
    public Result<PageResult<KnowledgeBase>> kb(@RequestParam(defaultValue = "1") int p, @RequestParam(required = false) String k) {
        return Result.ok(qaService.listKB(p, k));
    }

    @PostMapping("/kb")
    public Result<KnowledgeBase> addKB(@RequestBody KnowledgeBase kb) {
        return Result.ok(qaService.addKB(kb));
    }

    @PutMapping("/kb/{id}")
    public Result<?> updateKB(@PathVariable Long id, @RequestBody KnowledgeBase kb) {
        qaService.updateKB(id, kb);
        return Result.ok();
    }

    @DeleteMapping("/kb/{id}")
    public Result<?> delKB(@PathVariable Long id) {
        qaService.deleteKB(id);
        return Result.ok();
    }

    @GetMapping("/history")
    public Result<PageResult<QaAnswer>> hist(@RequestParam(defaultValue = "1") int p, @RequestHeader("Authorization") String a) {
        return Result.ok(qaService.getHistory(uid(a), p));
    }

    @PostMapping("/rate/{id}")
    public Result<?> rate(@PathVariable Long id, @RequestBody Map<String, Integer> b) {
        qaService.rateAnswer(id, b.get("rating"));
        return Result.ok();
    }

    @DeleteMapping("/history")
    public Result<?> clearHistory(@RequestHeader("Authorization") String a) {
        qaService.clearHistory(uid(a));
        return Result.ok();
    }
}
