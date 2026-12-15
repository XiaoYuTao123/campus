package com.compus.compusplatform.module8_club.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.compus.compusplatform.module8_club.entity.ActivitySignup;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SignupDAO extends BaseMapper<ActivitySignup> {
}
