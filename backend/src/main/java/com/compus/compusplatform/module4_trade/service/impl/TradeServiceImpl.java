package com.compus.compusplatform.module4_trade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.compus.compusplatform.common.PageResult;
import com.compus.compusplatform.module1_user.dao.UserDAO;
import com.compus.compusplatform.module4_trade.dao.FavoriteDAO;
import com.compus.compusplatform.module4_trade.dao.ItemDAO;
import com.compus.compusplatform.module4_trade.dao.TradeOrderDAO;
import com.compus.compusplatform.module4_trade.entity.Favorite;
import com.compus.compusplatform.module4_trade.entity.SecondHandItem;
import com.compus.compusplatform.module4_trade.entity.TradeOrder;
import com.compus.compusplatform.module4_trade.service.TradeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TradeServiceImpl implements TradeService {
    private final FavoriteDAO favoriteDAO;
    private final ItemDAO itemDAO;
    private final TradeOrderDAO tradeOrderDAO;
    private final UserDAO userDAO;

    public TradeServiceImpl(FavoriteDAO favoriteDAO, ItemDAO itemDAO, TradeOrderDAO tradeOrderDAO, UserDAO userDAO) {
        this.favoriteDAO = favoriteDAO;
        this.itemDAO = itemDAO;
        this.tradeOrderDAO = tradeOrderDAO;
        this.userDAO = userDAO;
    }

    private void fillSellerName(java.util.List<SecondHandItem> items) {
        for (SecondHandItem item : items) {
            var user = userDAO.selectById(item.getSellerId());
            if (user != null) item.setSellerName(user.getNickname());
        }
    }

    private void fillOrderInfo(java.util.List<TradeOrder> orders) {
        for (TradeOrder o : orders) {
            var buyer = userDAO.selectById(o.getBuyerId());
            if (buyer != null) o.setBuyerName(buyer.getNickname());
            var item = itemDAO.selectById(o.getItemId());
            if (item != null) o.setItemTitle(item.getTitle());
        }
    }

    @Override
    public PageResult<SecondHandItem> listItems(int page, String category, String keyword) {
        LambdaQueryWrapper<SecondHandItem> qw = new LambdaQueryWrapper<>();
        qw.eq(SecondHandItem::getStatus, "selling");
        if (category != null && !category.isEmpty()) qw.eq(SecondHandItem::getCategory, category);
        if (keyword != null && !keyword.isEmpty())
            qw.and(w -> w.like(SecondHandItem::getTitle, keyword).or().like(SecondHandItem::getDescription, keyword));
        qw.orderByDesc(SecondHandItem::getCreateTime);
        Page<SecondHandItem> p = itemDAO.selectPage(new Page<>(page, 10), qw);
        fillSellerName(p.getRecords());
        return new PageResult<>(p.getTotal(), page, 10, p.getRecords());
    }

    @Override
    public SecondHandItem getItemDetail(Long itemId) {
        SecondHandItem item = itemDAO.selectById(itemId);
        if (item != null) {
            item.setViewCount(item.getViewCount() + 1);
            itemDAO.updateById(item);
        }
        return item;
    }

    @Override
    public SecondHandItem publishItem(Long userId, SecondHandItem item) {
        item.setSellerId(userId);
        item.setStatus("selling");
        item.setViewCount(0);
        item.setCreateTime(LocalDateTime.now());
        itemDAO.insert(item);
        return item;
    }

    @Override
    @Transactional
    public TradeOrder placeOrder(Long buyerId, Long itemId, String remark) {
        SecondHandItem item = itemDAO.selectById(itemId);
        if (item == null || !"selling".equals(item.getStatus())) throw new RuntimeException("商品不可购买");
        if (item.getSellerId().equals(buyerId)) throw new RuntimeException("不能购买自己的商品");
        TradeOrder order = new TradeOrder();
        order.setItemId(itemId);
        order.setBuyerId(buyerId);
        order.setQuantity(1);   //默认买一件
        order.setTotalPrice(item.getPrice());
        order.setStatus("pending"); //订单状态：待发货
        order.setRemark(remark);
        order.setCreateTime(LocalDateTime.now());
        tradeOrderDAO.insert(order);
        item.setStatus("sold");
        itemDAO.updateById(item);
        return order;
    }

    @Override
    public void confirmReceived(Long userId, Long orderId) {
        TradeOrder order = tradeOrderDAO.selectById(orderId);
        if (order == null || !order.getBuyerId().equals(userId)) throw new RuntimeException("订单不存在");
        order.setStatus("completed");
        order.setConfirmTime(LocalDateTime.now());
        tradeOrderDAO.updateById(order);
    }

    @Override
    public void addFavorite(Long userId, Long itemId) {
        if (favoriteDAO.selectOne(new LambdaQueryWrapper<Favorite>().eq(Favorite::getUserId, userId).eq(Favorite::getItemId, itemId)) != null)
            return;
        Favorite f = new Favorite();
        f.setUserId(userId);
        f.setItemType("trade");
        f.setItemId(itemId);
        f.setCreateTime(LocalDateTime.now());
        favoriteDAO.insert(f);
    }

    @Override
    public void removeFavorite(Long uid, Long itemId) {
        favoriteDAO.delete(new LambdaQueryWrapper<Favorite>().eq(Favorite::getUserId, uid).eq(Favorite::getItemId, itemId));
    }

    @Override
    public List<SecondHandItem> listFavorites(Long userId) {
        List<Favorite> favs = favoriteDAO.selectList(new LambdaQueryWrapper<Favorite>().eq(Favorite::getUserId, userId).eq(Favorite::getItemType, "trade").orderByDesc(Favorite::getCreateTime));
        if (favs.isEmpty()) return List.of();
        List<Long> ids = favs.stream().map(Favorite::getItemId).toList();
        var items = itemDAO.selectBatchIds(ids);
        fillSellerName(items);
        return items;
    }

    @Override
    public PageResult<TradeOrder> listMyOrders(Long userId, int page) {
        LambdaQueryWrapper<TradeOrder> qw = new LambdaQueryWrapper<>();
        qw.eq(TradeOrder::getBuyerId, userId).orderByDesc(TradeOrder::getCreateTime);
        Page<TradeOrder> p = tradeOrderDAO.selectPage(new Page<>(page, 10), qw);
        fillOrderInfo(p.getRecords());
        return new PageResult<>(p.getTotal(), page, 10, p.getRecords());
    }

    @Override
    public PageResult<SecondHandItem> listMySales(Long userId, int page) {
        LambdaQueryWrapper<SecondHandItem> qw = new LambdaQueryWrapper<>();
        qw.eq(SecondHandItem::getSellerId, userId).orderByDesc(SecondHandItem::getCreateTime);
        Page<SecondHandItem> p = itemDAO.selectPage(new Page<>(page, 10), qw);
        fillSellerName(p.getRecords());
        return new PageResult<>(p.getTotal(), page, 10, p.getRecords());
    }

    @Override
    public void shipOrder(Long sellerId, Long orderId) {
        TradeOrder order = tradeOrderDAO.selectById(orderId);
        if (order == null) throw new RuntimeException("订单不存在");
        SecondHandItem item = itemDAO.selectById(order.getItemId());
        if (item == null || !item.getSellerId().equals(sellerId)) throw new RuntimeException("仅卖家可操作");
        if (!"pending".equals(order.getStatus())) throw new RuntimeException("订单状态不正确");
        order.setStatus("shipped");
        tradeOrderDAO.updateById(order);
    }

    @Override
    public SecondHandItem updateItem(Long userId, Long itemId, SecondHandItem item) {
        SecondHandItem exist = itemDAO.selectById(itemId);
        if (exist == null || !exist.getSellerId().equals(userId)) throw new RuntimeException("无权限");
        if (item.getTitle() != null) exist.setTitle(item.getTitle());
        if (item.getDescription() != null) exist.setDescription(item.getDescription());
        if (item.getCategory() != null) exist.setCategory(item.getCategory());
        if (item.getPrice() != null) exist.setPrice(item.getPrice());
        if (item.getImages() != null) exist.setImages(item.getImages());
        if (item.getItemCondition() != null) exist.setItemCondition(item.getItemCondition());
        itemDAO.updateById(exist);
        return exist;
    }

    @Override
    public java.util.List<String> listCategories() {
        return itemDAO.selectList(null).stream().map(SecondHandItem::getCategory).filter(c -> c != null && !c.isEmpty()).distinct().sorted().toList();
    }
}
