package com.compus.compusplatform.module7_library.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.compus.compusplatform.module7_library.entity.BorrowRecord;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface BorrowDAO extends BaseMapper<BorrowRecord> {
}
