package com.itzhong.model.dto;

import lombok.Data;

@Data
public class PasswordManageDto {

    private Long userId;

    private String newPassword;

    private String confirmPassword;
}
