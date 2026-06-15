package com.itzhong.server.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.itzhong.common.result.Result;
import com.itzhong.model.dto.PasswordManageDto;
import com.itzhong.model.dto.StudentQuery;
import com.itzhong.model.dto.TeacherQuery;
import com.itzhong.model.entity.User;
import com.itzhong.model.enums.RoleEnum;
import com.itzhong.server.common.service.IUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/user")
@Tag(name = "用户管理")
public class UserManageController {

    private final IUserService userService;

    @GetMapping("/teacherList")
    @Operation(summary = "获取教师列表")
    public Result<List<User>> getTeacherList(TeacherQuery teacherQuery) {
        return Result.ok(userService.getTeacherList(teacherQuery));
    }

    @GetMapping("/studentList")
    @Operation(summary = "获取学生列表")
    public Result<List<User>> getStudentList(StudentQuery studentQuery) {
        return Result.ok(userService.getStudentList(studentQuery));
    }

    @GetMapping("/adminList")
    @Operation(summary = "获取管理员列表")
    public Result<List<User>> getAdminList() {
        return Result.ok(userService.list(new LambdaQueryWrapper<User>()
                .eq(User::getRoleId,  RoleEnum.ADMIN)));
    }

    @PutMapping("{userId}")
    @Operation(summary = "封禁账号")
    public Result getStudentList(@PathVariable Long userId) {
        userService.update(new LambdaUpdateWrapper<User>()
                .eq(User::getId, userId)
                .set(User::getStatusId, 2));
        return Result.ok();
    }

    @PutMapping("/password")
    @Operation(summary = "修改用户密码")
    public Result updatePassword(@RequestBody PasswordManageDto passwordManageDto) {
        userService.updatePassword(passwordManageDto);
        return Result.ok();
    }

}
