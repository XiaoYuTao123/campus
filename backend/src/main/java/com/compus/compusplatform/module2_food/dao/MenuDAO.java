package com.compus.compusplatform.module2_food.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.compus.compusplatform.module2_food.entity.MenuItem;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MenuDAO extends BaseMapper<MenuItem> {
}
