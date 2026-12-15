package com.compus.compusplatform.module4_trade.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.compus.compusplatform.module4_trade.entity.SecondHandItem;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ItemDAO extends BaseMapper<SecondHandItem> {
}
