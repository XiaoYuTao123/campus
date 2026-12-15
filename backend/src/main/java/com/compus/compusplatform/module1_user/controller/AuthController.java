package com.compus.compusplatform.module1_user.controller;

import com.compus.compusplatform.common.Result;
import com.compus.compusplatform.module1_user.dto.LoginDTO;
import com.compus.compusplatform.module1_user.dto.RegisterDTO;
import com.compus.compusplatform.module1_user.service.SmsService;
import com.compus.compusplatform.module1_user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserService userService;
    private final SmsService smsService;

    public AuthController(UserService userService, SmsService smsService) {
        this.userService = userService;
        this.smsService = smsService;
    }

    @PostMapping("/login")
    public Result<?> login(@Valid @RequestBody LoginDTO dto) {
        return Result.ok(userService.login(dto));
    }

    @PostMapping("/register")
    public Result<?> register(@Valid @RequestBody RegisterDTO dto) {
        return Result.ok(userService.register(dto));
    }

    @GetMapping("/sms")
    public Result<?> sendSms(@RequestParam String phone) {
        String code = smsService.sendCode(phone);
        return Result.ok(code);
    }

    @PostMapping("/login/sms")
    public Result<?> smsLogin(@RequestBody Map<String, String> body) {
        return Result.ok(userService.smsLogin(body.get("phone"), body.get("code")));
    }

    @PostMapping("/forgot-password")
    public Result<?> forgotPassword(@RequestBody Map<String, String> body) {
        userService.resetPassword(body.get("phone"), body.get("code"), body.get("newPassword"));
        return Result.ok();
    }
}
