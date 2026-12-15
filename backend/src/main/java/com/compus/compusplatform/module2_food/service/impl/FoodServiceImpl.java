package com.compus.compusplatform.module2_food.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.compus.compusplatform.common.PageResult;
import com.compus.compusplatform.module2_food.dao.MenuDAO;
import com.compus.compusplatform.module2_food.dao.OrderDAO;
import com.compus.compusplatform.module2_food.dao.OrderItemDAO;
import com.compus.compusplatform.module2_food.dao.UserPreferenceDAO;
import com.compus.compusplatform.module2_food.entity.FoodOrder;
import com.compus.compusplatform.module2_food.entity.MenuItem;
import com.compus.compusplatform.module2_food.entity.OrderItem;
import com.compus.compusplatform.module2_food.entity.UserPreference;
import com.compus.compusplatform.module2_food.service.FoodService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class FoodServiceImpl implements FoodService {
    private final MenuDAO menuDAO;
    private final OrderDAO orderDAO;
    private final OrderItemDAO orderItemDAO;
    private final UserPreferenceDAO userPreferenceDAO;

    public FoodServiceImpl(MenuDAO menuDAO, OrderDAO orderDAO, OrderItemDAO orderItemDAO, UserPreferenceDAO userPreferenceDAO) {
        this.menuDAO = menuDAO;
        this.orderDAO = orderDAO;
        this.orderItemDAO = orderItemDAO;
        this.userPreferenceDAO = userPreferenceDAO;
    }

    @Override
    public PageResult<MenuItem> listMenu(int page, int size, String category, String keyword) {
        LambdaQueryWrapper<MenuItem> qw = new LambdaQueryWrapper<>();
        qw.eq(MenuItem::getStatus, 1);
        if (category != null && !category.isEmpty()) qw.eq(MenuItem::getCategory, category);
        if (keyword != null && !keyword.isEmpty()) qw.like(MenuItem::getName, keyword);
        qw.orderByDesc(MenuItem::getSalesCount);
        Page<MenuItem> p = menuDAO.selectPage(new Page<>(page, size), qw);
        return new PageResult<>(p.getTotal(), page, size, p.getRecords());
    }

    @Override
    public MenuItem getById(Long id) {
        return menuDAO.selectById(id);
    }

    @Override
    @Transactional
    public FoodOrder placeOrder(Long userId, Long itemId, Integer quantity, String remark) {
        MenuItem item = menuDAO.selectById(itemId);
        if (item == null || item.getStatus() == 0) throw new RuntimeException("菜品不存在或已下架");
        BigDecimal total = item.getPrice().multiply(BigDecimal.valueOf(quantity));
        FoodOrder order = new FoodOrder();
        order.setUserId(userId);
        order.setTotalPrice(total);
        order.setStatus("pending");
        order.setRemark(remark);
        order.setCreateTime(LocalDateTime.now());
        orderDAO.insert(order);
        OrderItem oi = new OrderItem();
        oi.setOrderId(order.getId());
        oi.setMenuItemId(itemId);
        oi.setQuantity(quantity);
        oi.setPrice(item.getPrice());
        orderItemDAO.insert(oi);
        item.setSalesCount(item.getSalesCount() + quantity);
        menuDAO.updateById(item);

        //更新用户偏爱
        UserPreference pref = userPreferenceDAO.selectOne(new LambdaQueryWrapper<UserPreference>().eq(UserPreference::getUserId, userId).eq(UserPreference::getMenuItemId, itemId));
        if (pref == null) {
            pref = new UserPreference();
            pref.setUserId(userId);
            pref.setMenuItemId(itemId);
            pref.setRating(4.0);
            pref.setOrderCount(1);
            userPreferenceDAO.insert(pref);
        } else {
            pref.setOrderCount(pref.getOrderCount() + 1);
            userPreferenceDAO.updateById(pref);
        }
        return order;
    }

    @Override
    public PageResult<FoodOrder> listOrders(Long userId, int page) {
        LambdaQueryWrapper<FoodOrder> qw = new LambdaQueryWrapper<>();
        qw.eq(FoodOrder::getUserId, userId).orderByDesc(FoodOrder::getCreateTime);
        Page<FoodOrder> p = orderDAO.selectPage(new Page<>(page, 10), qw);
        for (FoodOrder o : p.getRecords()) {
            List<OrderItem> items = orderItemDAO.selectList(new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, o.getId()));
            if (!items.isEmpty()) {
                MenuItem item = menuDAO.selectById(items.get(0).getMenuItemId());
                if (item != null) o.setItemName(item.getName());
            }
        }
        return new PageResult<>(p.getTotal(), page, 10, p.getRecords());
    }

    @Override
    public void pay(Long userId, Long orderId) {
        FoodOrder order = orderDAO.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) throw new RuntimeException("订单不存在");
        order.setStatus("paid");
        order.setPayTime(LocalDateTime.now());
        orderDAO.updateById(order);
    }

    @Override
    public List<MenuItem> getRecommend(Long userId) {
        return menuDAO.selectList(new LambdaQueryWrapper<MenuItem>().eq(MenuItem::getStatus, 1).orderByDesc(MenuItem::getSalesCount).last("LIMIT 10"));
    }

    @Override
    public MenuItem addMenuItem(MenuItem item) {
        if (item.getStatus() == null) item.setStatus(1);
        if (item.getSalesCount() == null) item.setSalesCount(0);
        menuDAO.insert(item);
        return item;
    }

    @Override
    public MenuItem updateMenuItem(Long id, MenuItem item) {
        MenuItem exist = menuDAO.selectById(id);
        if (exist == null) throw new RuntimeException("菜品不存在");
        if (item.getName() != null) exist.setName(item.getName());
        if (item.getCategory() != null) exist.setCategory(item.getCategory());
        if (item.getPrice() != null) exist.setPrice(item.getPrice());
        if (item.getDescription() != null) exist.setDescription(item.getDescription());
        if (item.getImage() != null) exist.setImage(item.getImage());
        menuDAO.updateById(exist);
        return exist;
    }

    @Override
    public void toggleMenuItem(Long id) {
        MenuItem item = menuDAO.selectById(id);
        if (item == null) throw new RuntimeException("菜品不存在");
        item.setStatus(item.getStatus() == 1 ? 0 : 1);
        menuDAO.updateById(item);
    }

    @Override
    public void deleteOrder(Long orderId) {
        FoodOrder order = orderDAO.selectById(orderId);
        if (order == null) throw new RuntimeException("订单不存在");
        if (!"paid".equals(order.getStatus()) && !"pending".equals(order.getStatus()))
            throw new RuntimeException("仅可删除已支付或待支付的订单");
        orderItemDAO.delete(new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId));
        orderDAO.deleteById(orderId);
    }

    @Override
    public java.util.List<String> listCategories() {
        return menuDAO.selectList(null).stream().map(MenuItem::getCategory).filter(c -> c != null && !c.isEmpty()).distinct().sorted().toList();
    }
}
