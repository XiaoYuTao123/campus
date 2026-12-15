package com.compus.compusplatform.module1_user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterDTO {
    @NotBlank
    @Size(min = 3, max = 50, message = "账号长度3-50")
    private String account;
    @NotBlank
    @Size(min = 6, max = 20, message = "密码长度6-20")
    private String password;
    @NotBlank
    @Size(min = 1, max = 50, message = "昵称不能为空")
    private String nickname;
    private String phone;
}
