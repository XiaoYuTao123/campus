package com.compus.compusplatform.module1_user.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateUserDTO {
    @Size(min = 1, max = 50)
    private String nickname;
    private String avatar;
    private String phone;
    private String email;
}
