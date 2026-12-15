package com.compus.compusplatform.module2_food.service;

import com.compus.compusplatform.common.PageResult;
import com.compus.compusplatform.module2_food.entity.FoodOrder;
import com.compus.compusplatform.module2_food.entity.MenuItem;

public interface FoodService {
    PageResult<MenuItem> listMenu(int page, int size, String category, String keyword);

    MenuItem getById(Long id);

    FoodOrder placeOrder(Long userId, Long itemId, Integer quantity, String remark);

    PageResult<FoodOrder> listOrders(Long uid, int page);

    void pay(Long uid, Long orderId);

    Object getRecommend(Long uid);

    MenuItem addMenuItem(MenuItem item);

    MenuItem updateMenuItem(Long id, MenuItem item);

    void toggleMenuItem(Long id);

    void deleteOrder(Long orderId);

    Object listCategories();
}
