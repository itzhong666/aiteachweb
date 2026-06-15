package com.itzhong.server.common.controller;

import com.itzhong.common.result.Result;
import com.itzhong.model.dto.PassWordDto;
import com.itzhong.model.dto.UserInfoDto;
import com.itzhong.model.vo.UserInfoVo;
import com.itzhong.server.common.service.UserInfoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "学生和教师信息管理")
@RestController
@RequestMapping("/common/userInfo")
public class UserInfoController {

    @Autowired
    private UserInfoService userInfoService;

    @PostMapping
    @Operation(summary = "获取用户信息")
    public  Result<? extends UserInfoVo> getUserInfo(){
        return Result.ok(userInfoService.getUserInfo());
    }

    @PutMapping
    @Operation(summary = "修改用户信息")
    public <T extends UserInfoDto> Result updateUserInfo(@RequestBody T userInfoDto){
        userInfoService.updateUserInfo(userInfoDto);
        return Result.ok();
    }

    @PutMapping("/resetPassword")
    @Operation(summary = "修改用户密码")
    public  Result resetPassword(@RequestBody PassWordDto passWordDto){
        userInfoService.resetPassword(passWordDto);
        return Result.ok();
    }


}
