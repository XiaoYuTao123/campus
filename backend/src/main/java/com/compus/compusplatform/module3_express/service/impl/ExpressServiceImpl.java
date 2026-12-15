package com.compus.compusplatform.module3_express.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.compus.compusplatform.common.PageResult;
import com.compus.compusplatform.module3_express.dao.ExpressOrderDAO;
import com.compus.compusplatform.module3_express.dao.ExpressTaskDAO;
import com.compus.compusplatform.module3_express.entity.ExpressOrder;
import com.compus.compusplatform.module3_express.entity.ExpressTask;
import com.compus.compusplatform.module3_express.service.ExpressService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class ExpressServiceImpl implements ExpressService {
    private final ExpressTaskDAO expressTaskDAO;
    private final ExpressOrderDAO expressOrderDAO;

    public ExpressServiceImpl(ExpressTaskDAO expressTaskDAO, ExpressOrderDAO expressOrderDAO) {
        this.expressTaskDAO = expressTaskDAO;
        this.expressOrderDAO = expressOrderDAO;
    }

    @Override
    public ExpressTask publishTask(Long userId, ExpressTask task) {
        task.setPublisherId(userId);
        task.setStatus("open");
        task.setCreateTime(LocalDateTime.now());
        expressTaskDAO.insert(task);
        return task;
    }

    @Override
    public PageResult<ExpressTask> listTasks(int page, String keyword) {
        LambdaQueryWrapper<ExpressTask> qw = new LambdaQueryWrapper<>();
        qw.eq(ExpressTask::getStatus, "open");
        if (keyword != null && !keyword.isEmpty())
            qw.like(ExpressTask::getDescription, keyword);
        qw.orderByDesc(ExpressTask::getCreateTime);
        Page<ExpressTask> p = expressTaskDAO.selectPage(new Page<>(page, 10), qw);
        return new PageResult<>(p.getTotal(), page, 10, p.getRecords());
    }

    @Override
    public PageResult<ExpressTask> listTakerTasks(Long takerId, int page, int size, String status) {
        LambdaQueryWrapper<ExpressTask> qw = new LambdaQueryWrapper<>();
        qw.eq(ExpressTask::getTakerId, takerId);
        if (status != null && !status.isEmpty()) {
            qw.eq(ExpressTask::getStatus, status);
        }
        qw.orderByDesc(ExpressTask::getCreateTime);
        Page<ExpressTask> p = expressTaskDAO.selectPage(new Page<>(page, size), qw);
        return new PageResult<>(p.getTotal(), page, size, p.getRecords());
    }

    @Override
    public ExpressTask getTaskDetail(Long taskId) {
        return expressTaskDAO.selectById(taskId);
    }

    @Override
    @Transactional
    public ExpressOrder acceptTask(Long takerId, Long taskId) {
        ExpressTask task = expressTaskDAO.selectById(taskId);
        if (task == null || !"open".equals(task.getStatus()))
            throw new RuntimeException("任务不可接");
        task.setTakerId(takerId);
        task.setStatus("accepted");
        expressTaskDAO.updateById(task);
        ExpressOrder order = new ExpressOrder();
        order.setTaskId(taskId);
        order.setTakerId(takerId);
        order.setStatus("accepted");
        order.setAcceptTime(LocalDateTime.now());
        expressOrderDAO.insert(order);
        return order;
    }

    @Override
    public void confirmPickup(Long userId, Long taskId, String photo) {
        ExpressOrder order = expressOrderDAO.selectOne(new LambdaQueryWrapper<ExpressOrder>()
                .eq(ExpressOrder::getTaskId, taskId));
        if (order == null) throw new RuntimeException("订单不存在");
        order.setPickupPhoto(photo);
        order.setStatus("picked");
        order.setPickupTime(LocalDateTime.now());
        expressOrderDAO.updateById(order);
        ExpressTask task = expressTaskDAO.selectById(taskId);
        task.setStatus("picked");
        expressTaskDAO.updateById(task);
    }

    @Override
    public void confirmDeliver(Long userId, Long taskId) {
        ExpressOrder order = expressOrderDAO.selectOne(new LambdaQueryWrapper<ExpressOrder>()
                .eq(ExpressOrder::getTaskId, taskId));
        if (order == null) throw new RuntimeException("订单不存在");
        order.setStatus("delivered");
        order.setDeliverTime(LocalDateTime.now());
        expressOrderDAO.updateById(order);
        ExpressTask task = expressTaskDAO.selectById(taskId);
        task.setStatus("delivered");
        expressTaskDAO.updateById(task);
    }

    @Override
    public void rateTaker(Long userId, Long orderId, Integer rating, String comment) {
        ExpressOrder order = expressOrderDAO.selectById(orderId);
        if (order == null) throw new RuntimeException("订单不存在");
        order.setRating(rating);
        order.setComment(comment);
        expressOrderDAO.updateById(order);
    }

    @Override
    public void deleteTask(Long userId, Long taskId) {
        ExpressTask task = expressTaskDAO.selectById(taskId);
        if (task == null) throw new RuntimeException("任务不存在");
        if (!task.getPublisherId().equals(userId)) throw new RuntimeException("仅发布者可删除");
        if ("open".equals(task.getStatus()) || "accepted".equals(task.getStatus()))
            throw new RuntimeException("仅可删除已取件或已送达的任务");
        expressTaskDAO.deleteById(taskId);
        var order = expressOrderDAO.selectOne(new LambdaQueryWrapper<ExpressOrder>().eq(ExpressOrder::getTaskId, taskId));
        if (order != null) expressOrderDAO.deleteById(order.getId());
    }
}
