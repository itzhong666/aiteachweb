package com.itzhong.model.dto;

import com.itzhong.model.enums.RoleEnum;
import lombok.Data;

@Data
public class RegisterDto {

    private String passwordHash;

    private String rePasswordHash;

    private RoleEnum roleId;

    private String phone;

    private String code;
}
