package com.itzhong.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "登录信息")
public class LoginVo {
    
    @Schema(description="密码")
    private String password;

    @Schema(description="验证码key")
    private String captchaKey;

    @Schema(description="验证码code")
    private String captchaCode;

    @Schema(description="手机验证码code")
    private String code;

    @Schema(description="手机号")
    private String phone;
}
