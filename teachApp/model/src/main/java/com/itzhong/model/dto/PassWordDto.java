package com.itzhong.model.dto;

import lombok.Data;

@Data
public class PassWordDto {

    private String oldPassword;

    private String newPassword;

    private String confirmPassword;

}
