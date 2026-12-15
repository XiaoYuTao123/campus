package com.compus.compusplatform.module3_express.controller;

import com.compus.compusplatform.common.JwtUtil;
import com.compus.compusplatform.common.PageResult;
import com.compus.compusplatform.common.Result;
import com.compus.compusplatform.module3_express.entity.ExpressOrder;
import com.compus.compusplatform.module3_express.entity.ExpressTask;
import com.compus.compusplatform.module3_express.service.ExpressService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/express")
public class ExpressController {
    private final ExpressService expressService;
    private final JwtUtil jwtUtil;

    public ExpressController(ExpressService expressService, JwtUtil jwtUtil) {
        this.expressService = expressService;
        this.jwtUtil = jwtUtil;
    }

    private Long uid(String auth) {
        return jwtUtil.getUserId(auth.substring(7));
    }

    private String role(String auth) {
        return jwtUtil.getRole(auth.substring(7));
    }

    private void requireTaker(String auth) {
        if (!"taker".equals(role(auth)) && !"admin".equals(role(auth))) throw new RuntimeException("仅代取员可操作");
    }

    @PostMapping("/task")
    public Result<ExpressTask> publish(@RequestBody ExpressTask task, @RequestHeader("Authorization") String auth) {
        return Result.ok(expressService.publishTask(uid(auth), task));
    }

    @GetMapping("/tasks")
    public Result<PageResult<ExpressTask>> list(@RequestParam(defaultValue = "1") int page, @RequestParam(required = false) String keyword) {
        return Result.ok(expressService.listTasks(page, keyword));
    }

    @GetMapping("/task/{id}")
    public Result<ExpressTask> detail(@PathVariable Long id) {
        return Result.ok(expressService.getTaskDetail(id));
    }

    @GetMapping("/taker/tasks")
    public Result<PageResult<ExpressTask>> listMyTasks(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size, @RequestParam(required = false) String status, @RequestHeader("Authorization") String auth) {
        requireTaker(auth);
        return Result.ok(expressService.listTakerTasks(uid(auth), page, size, status));
    }

    @PostMapping("/accept/{taskId}")
    public Result<ExpressOrder> accept(@PathVariable Long taskId, @RequestHeader("Authorization") String auth) {
        requireTaker(auth);
        return Result.ok(expressService.acceptTask(uid(auth), taskId));
    }

    @PostMapping("/pickup/{taskId}")
    public Result<?> pickup(@PathVariable Long taskId, @RequestBody Map<String, String> body, @RequestHeader("Authorization") String auth) {
        requireTaker(auth);
        expressService.confirmPickup(uid(auth), taskId, body.get("photo"));
        return Result.ok();
    }

    @PostMapping("/deliver/{taskId}")
    public Result<?> deliver(@PathVariable Long taskId, @RequestHeader("Authorization") String auth) {
        requireTaker(auth);
        expressService.confirmDeliver(uid(auth), taskId);
        return Result.ok();
    }

    @PostMapping("/rate/{orderId}")
    public Result<?> rate(@PathVariable Long orderId, @RequestBody Map<String, Object> body, @RequestHeader("Authorization") String auth) {
        expressService.rateTaker(uid(auth), orderId, Integer.valueOf(body.get("rating").toString()), (String) body.getOrDefault("comment", ""));
        return Result.ok();
    }

    @DeleteMapping("/task/{taskId}")
    public Result<?> deleteTask(@PathVariable Long taskId, @RequestHeader("Authorization") String auth) {
        expressService.deleteTask(uid(auth), taskId);
        return Result.ok();
    }
}
