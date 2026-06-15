package com.itzhong.server.common.controller;

import com.itzhong.common.result.Result;
import com.itzhong.model.vo.CaptchaVo;
import com.itzhong.model.vo.LoginVo;
import com.itzhong.server.common.service.ILoginService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "学生和教师登录管理")
@RestController
@RequestMapping("/common/login")
public class LoginController {

    @Autowired
    private ILoginService service;

    @Operation(summary = "获取图形验证码")
    @GetMapping("/captcha")
    public Result<CaptchaVo> getCaptcha() {
        CaptchaVo captcha = service.getCaptcha();
        return Result.ok(captcha);
    }

    @Operation(summary = "普通登录")
    @PostMapping
    public Result<String> login(@RequestBody LoginVo loginVo) {
        String token=service.login(loginVo);
        return Result.ok(token);
    }

    @Operation(summary = "忘记密码登录")
    @PostMapping("/phone")
    public Result<String> loginByPhone(@RequestBody LoginVo loginVo) {
        String token=service.loginByPhone(loginVo);
        return Result.ok(token);
    }

}