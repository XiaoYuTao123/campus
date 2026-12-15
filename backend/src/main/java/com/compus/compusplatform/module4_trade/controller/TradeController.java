package com.compus.compusplatform.module4_trade.controller;

import com.compus.compusplatform.common.JwtUtil;
import com.compus.compusplatform.common.PageResult;
import com.compus.compusplatform.common.Result;
import com.compus.compusplatform.module4_trade.entity.SecondHandItem;
import com.compus.compusplatform.module4_trade.entity.TradeOrder;
import com.compus.compusplatform.module4_trade.service.TradeService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/trade")
public class TradeController {
    private final TradeService tradeService;
    private final JwtUtil jwtUtil;

    public TradeController(TradeService tradetradeService, JwtUtil jwtUtil) {
        this.tradeService = tradetradeService;
        this.jwtUtil = jwtUtil;
    }

    private Long uid(String auth) {
        return jwtUtil.getUserId(auth.substring(7));
    }

    @GetMapping("/items")
    public Result<PageResult<SecondHandItem>> list(@RequestParam(defaultValue = "1") int page, @RequestParam(required = false) String category, @RequestParam(required = false) String keyword) {
        return Result.ok(tradeService.listItems(page, category, keyword));
    }

    @GetMapping("/item/{id}")
    public Result<SecondHandItem> detail(@PathVariable Long id) {
        return Result.ok(tradeService.getItemDetail(id));
    }

    @PostMapping("/item")
    public Result<SecondHandItem> publish(@RequestBody SecondHandItem item, @RequestHeader("Authorization") String auth) {
        return Result.ok(tradeService.publishItem(uid(auth), item));
    }

    @PostMapping("/order/{itemId}")
    public Result<TradeOrder> order(@PathVariable Long itemId, @RequestBody Map<String, String> body, @RequestHeader("Authorization") String auth) {
        return Result.ok(tradeService.placeOrder(uid(auth), itemId, body.getOrDefault("remark", "")));
    }

    @PostMapping("/confirm/{orderId}")
    public Result<?> confirm(@PathVariable Long orderId, @RequestHeader("Authorization") String auth) {
        tradeService.confirmReceived(uid(auth), orderId);
        return Result.ok();
    }

    @PostMapping("/favorite/{itemId}")
    public Result<?> addFav(@PathVariable Long itemId, @RequestHeader("Authorization") String auth) {
        tradeService.addFavorite(uid(auth), itemId);
        return Result.ok();
    }

    @DeleteMapping("/favorite/{itemId}")
    public Result<?> delFav(@PathVariable Long itemId, @RequestHeader("Authorization") String auth) {
        tradeService.removeFavorite(uid(auth), itemId);
        return Result.ok();
    }

    @GetMapping("/favorites")
    public Result<?> myFavs(@RequestHeader("Authorization") String auth) {
        return Result.ok(tradeService.listFavorites(uid(auth)));
    }

    @GetMapping("/orders")
    public Result<PageResult<TradeOrder>> myOrders(@RequestParam(defaultValue = "1") int page, @RequestHeader("Authorization") String auth) {
        return Result.ok(tradeService.listMyOrders(uid(auth), page));
    }

    @GetMapping("/sales")
    public Result<PageResult<SecondHandItem>> mySales(@RequestParam(defaultValue = "1") int page, @RequestHeader("Authorization") String auth) {
        return Result.ok(tradeService.listMySales(uid(auth), page));
    }

    @PostMapping("/ship/{orderId}")
    public Result<?> ship(@PathVariable Long orderId, @RequestHeader("Authorization") String auth) {
        tradeService.shipOrder(uid(auth), orderId);
        return Result.ok();
    }

    @PutMapping("/item/{id}")
    public Result<SecondHandItem> updateItem(@PathVariable Long id, @RequestBody SecondHandItem item, @RequestHeader("Authorization") String auth) {
        return Result.ok(tradeService.updateItem(uid(auth), id, item));
    }

    @GetMapping("/categories")
    public Result<?> categories() {
        return Result.ok(tradeService.listCategories());
    }
}

