package com.compus.compusplatform.module1_user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.compus.compusplatform.common.JwtUtil;
import com.compus.compusplatform.module1_user.dao.UserDAO;
import com.compus.compusplatform.module1_user.dto.LoginDTO;
import com.compus.compusplatform.module1_user.dto.RegisterDTO;
import com.compus.compusplatform.module1_user.entity.User;
import com.compus.compusplatform.module1_user.service.SmsService;
import com.compus.compusplatform.module1_user.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

@Service
public class UserServiceImpl implements UserService {

    private final UserDAO userDAO;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final SmsService smsService;

    public UserServiceImpl(UserDAO userDAO, PasswordEncoder passwordEncoder, JwtUtil jwtUtil, SmsService smsService) {
        this.userDAO = userDAO;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.smsService = smsService;
    }

    @Override
    public Map<String, Object> login(LoginDTO dto) {
        String loginId = dto.getAccount();
        User user = userDAO.selectOne(new LambdaQueryWrapper<User>().eq(User::getAccount, loginId).or().eq(User::getPhone, loginId).or().eq(User::getEmail, loginId));
        if (user == null || user.getStatus() == 0) {
            throw new RuntimeException("账号/手机号/邮箱不存在或已禁用");
        }
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        String token = jwtUtil.generateToken(user.getId(), user.getRole());
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", user);
        return result;
    }

    @Override
    public User register(RegisterDTO dto) {
        if (userDAO.selectOne(new LambdaQueryWrapper<User>().eq(User::getAccount, dto.getAccount())) != null) {
            throw new RuntimeException("账号已存在");
        }
        User user = new User();
        user.setAccount(dto.getAccount());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(dto.getNickname());
        user.setPhone(dto.getPhone());
        user.setRole("student");
        user.setStatus(1);
        userDAO.insert(user);   //插入新用户
        smsService.sendCode(dto.getPhone());    //同时根据手机号发送验证码
        return user;
    }

    @Override
    public User getById(Long userId) {
        return userDAO.selectById(userId);
    }

    @Override
    public User updateInfo(Long userId, User updates) {
        updates.setId(userId);
        updates.setPassword(null);
        userDAO.updateById(updates);
        return userDAO.selectById(userId);
    }

    @Override
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = userDAO.selectById(userId);
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new RuntimeException("原密码错误");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userDAO.updateById(user);
    }

    @Override
    public User getByAccount(String account) {
        return userDAO.selectOne(new LambdaQueryWrapper<User>().eq(User::getAccount, account));
    }

    @Override
    public Map<String, Object> smsLogin(String phone, String code) {
        if (!smsService.verifyCode(phone, code)) {
            throw new RuntimeException("验证码错误");
        }
        User user = userDAO.selectOne(new LambdaQueryWrapper<User>().eq(User::getPhone, phone));
        if (user == null || user.getStatus() == 0) {
            throw new RuntimeException("手机号未注册或已禁用");
        }
        String token = jwtUtil.generateToken(user.getId(), user.getRole());
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", user);
        return result;
    }

    @Override
    public void resetPassword(String phone, String code, String newPassword) {
        if (!smsService.verifyCode(phone, code)) {
            throw new RuntimeException("验证码错误");
        }
        User user = userDAO.selectOne(new LambdaQueryWrapper<User>().eq(User::getPhone, phone));
        if (user == null) {
            throw new RuntimeException("手机号未注册");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userDAO.updateById(user);
    }
}
