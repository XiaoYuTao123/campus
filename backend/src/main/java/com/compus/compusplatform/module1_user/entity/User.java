package com.compus.compusplatform.module1_user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("user")  //mybatis-plus：与user表映射
public class User {
    @TableId(type = IdType.AUTO)    //mybatis-plus：主键自增
    private Long id;
    private String account;
    private String password;
    private String nickname;
    private String avatar;
    private String role;
    private String phone;
    private String email;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
