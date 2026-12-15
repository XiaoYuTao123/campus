package com.compus.compusplatform.module2_food.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.compus.compusplatform.module2_food.entity.FoodOrder;
import com.compus.compusplatform.module2_food.entity.OrderItem;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderDAO extends BaseMapper<FoodOrder> {
}
