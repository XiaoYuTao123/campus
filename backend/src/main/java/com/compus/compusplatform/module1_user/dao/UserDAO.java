package com.compus.compusplatform.module1_user.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.compus.compusplatform.module1_user.entity.User;
import org.apache.ibatis.annotations.Mapper;


@Mapper
public interface UserDAO extends BaseMapper<User> {
}
