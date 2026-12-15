package com.compus.compusplatform.module10_qa.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.compus.compusplatform.module10_qa.entity.QaQuestion;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface QuestionDAO extends BaseMapper<QaQuestion> {
}
