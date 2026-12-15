package com.compus.compusplatform.module4_trade.service;

import com.compus.compusplatform.common.PageResult;
import com.compus.compusplatform.module4_trade.entity.SecondHandItem;
import com.compus.compusplatform.module4_trade.entity.TradeOrder;

public interface TradeService {
    PageResult<SecondHandItem> listItems(int page, String category, String keyword);

    SecondHandItem getItemDetail(Long id);

    SecondHandItem publishItem(Long uid, SecondHandItem item);

    TradeOrder placeOrder(Long uid, Long itemId, String remark);

    void confirmReceived(Long uid, Long orderId);

    void addFavorite(Long uid, Long itemId);

    void removeFavorite(Long uid, Long itemId);

    Object listFavorites(Long uid);

    PageResult<TradeOrder> listMyOrders(Long uid, int page);

    PageResult<SecondHandItem> listMySales(Long uid, int page);

    void shipOrder(Long uid, Long orderId);

    SecondHandItem updateItem(Long uid, Long id, SecondHandItem item);

    Object listCategories();
}
