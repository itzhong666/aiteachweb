package com.itzhong.server.common.controller;

import com.itzhong.common.result.Result;
import com.itzhong.model.dto.RegisterDto;
import com.itzhong.server.common.service.IRegisterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "学生和教师注册管理")
@RestController
@RequestMapping("/common/register")
public class RegisterController {

    @Autowired
    private IRegisterService  registerService;

    @Operation(summary = "用户注册")
    @PostMapping
    public Result register(@RequestBody RegisterDto user) {
        registerService.register(user);
        return Result.ok();
    }

    @GetMapping("getCode")
    @Operation(summary = "获取短信验证码")
    public Result getCode(@RequestParam String phone) {
        registerService.getSMSCode(phone);
        return Result.ok();
    }

}
