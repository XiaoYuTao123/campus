package com.compus.compusplatform.module5_lostfound.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.compus.compusplatform.module5_lostfound.entity.FoundItem;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface FoundItemDAO extends BaseMapper<FoundItem> {
}
