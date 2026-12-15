package com.compus.compusplatform.module3_express.service;

import com.compus.compusplatform.common.PageResult;
import com.compus.compusplatform.module3_express.entity.ExpressOrder;
import com.compus.compusplatform.module3_express.entity.ExpressTask;

public interface ExpressService {
    ExpressTask publishTask(Long uid, ExpressTask task);

    PageResult<ExpressTask> listTasks(int page, String keyword);

    ExpressTask getTaskDetail(Long id);

    PageResult<ExpressTask> listTakerTasks(Long uid, int page, int size, String status);

    ExpressOrder acceptTask(Long uid, Long taskId);

    void confirmPickup(Long uid, Long taskId, String photo);

    void confirmDeliver(Long uid, Long taskId);

    void rateTaker(Long uid, Long orderId, Integer rating, String comment);

    void deleteTask(Long uid, Long taskId);
}
