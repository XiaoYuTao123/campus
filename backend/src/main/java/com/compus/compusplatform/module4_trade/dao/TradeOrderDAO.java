package com.compus.compusplatform.module4_trade.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.compus.compusplatform.module4_trade.entity.TradeOrder;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TradeOrderDAO extends BaseMapper<TradeOrder> {
}
