package com.compus.compusplatform.module10_qa.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.compus.compusplatform.module10_qa.entity.QaAnswer;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AnswerDAO extends BaseMapper<QaAnswer> {
}
