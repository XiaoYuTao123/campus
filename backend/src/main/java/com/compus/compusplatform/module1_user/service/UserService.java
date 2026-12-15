package com.compus.compusplatform.module1_user.service;


import com.compus.compusplatform.module1_user.dto.LoginDTO;
import com.compus.compusplatform.module1_user.dto.RegisterDTO;
import com.compus.compusplatform.module1_user.entity.User;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Map;
import java.util.Objects;

public interface UserService {
    Map<String, Object> login(LoginDTO dto);

    User register(RegisterDTO dto);

    User getById(Long userId);

    User updateInfo(Long userId, User updates);

    void changePassword(Long userId, @NotBlank String oldPassword, @NotBlank @Size(min = 6, max = 20) String newPassword);


    User getByAccount(String account);

    Map<String, Object> smsLogin(String phone, String code);

    void resetPassword(String phone, String code, String newPassword);
}
