package com.compus.compusplatform.module2_food.controller;

import com.compus.compusplatform.common.JwtUtil;
import com.compus.compusplatform.common.PageResult;
import com.compus.compusplatform.common.Result;
import com.compus.compusplatform.module2_food.entity.FoodOrder;
import com.compus.compusplatform.module2_food.entity.MenuItem;
import com.compus.compusplatform.module2_food.service.FoodService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/menu")
public class MenuController {
    private final FoodService foodService;
    private final JwtUtil jwtUtil;

    public MenuController(FoodService foodService, JwtUtil jwtUtil) {
        this.foodService = foodService;
        this.jwtUtil = jwtUtil;
    }

    private Long uid(String auth) {
        return jwtUtil.getUserId(auth.substring(7));
    }

    @GetMapping("/list")
    public Result<PageResult<MenuItem>> list(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size, @RequestParam(required = false) String category, @RequestParam(required = false) String keyword) {
        return Result.ok(foodService.listMenu(page, size, category, keyword));
    }

    @GetMapping("/{id}")
    public Result<MenuItem> detail(@PathVariable Long id) {
        return Result.ok(foodService.getById(id));
    }

    @PostMapping("/order")
    public Result<FoodOrder> order(@RequestBody Map<String, Object> body, @RequestHeader("Authorization") String auth) {
        Long userId = uid(auth);
        Long itemId = Long.valueOf(body.get("itemId").toString());
        Integer quantity = Integer.valueOf(body.getOrDefault("quantity", 1).toString());
        String remark = (String) body.getOrDefault("remark", "");
        return Result.ok(foodService.placeOrder(userId, itemId, quantity, remark));
    }

    @GetMapping("/orders")
    public Result<PageResult<FoodOrder>> myOrders(@RequestParam(defaultValue = "1") int page, @RequestHeader("Authorization") String auth) {
        return Result.ok(foodService.listOrders(uid(auth), page));
    }

    @PostMapping("/pay/{orderId}")
    public Result<?> pay(@PathVariable Long orderId, @RequestHeader("Authorization") String auth) {
        foodService.pay(uid(auth), orderId);
        return Result.ok();
    }

    @GetMapping("/recommend")
    public Result<?> recommend(@RequestHeader("Authorization") String auth) {
        return Result.ok(foodService.getRecommend(uid(auth)));
    }

    // 菜品管理（admin/merchant）
    @PostMapping
    public Result<MenuItem> add(@RequestBody MenuItem item) {
        return Result.ok(foodService.addMenuItem(item));
    }

    @PutMapping("/{id}")
    public Result<MenuItem> update(@PathVariable Long id, @RequestBody MenuItem item) {
        return Result.ok(foodService.updateMenuItem(id, item));
    }

    @PutMapping("/{id}/toggle")
    public Result<?> toggle(@PathVariable Long id) {
        foodService.toggleMenuItem(id);
        return Result.ok();
    }

    @DeleteMapping("/order/{orderId}")
    public Result<?> deleteOrder(@PathVariable Long orderId) {
        foodService.deleteOrder(orderId);
        return Result.ok();
    }

    @GetMapping("/categories")
    public Result<?> categories() {
        return Result.ok(foodService.listCategories());
    }
}
