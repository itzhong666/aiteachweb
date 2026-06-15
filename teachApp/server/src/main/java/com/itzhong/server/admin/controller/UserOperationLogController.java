package com.itzhong.server.admin.controller;


import com.itzhong.common.result.Result;
import com.itzhong.model.vo.OperationVo;
import com.itzhong.server.admin.service.IUserOperationLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author itzhong
 * @since 2025-07-16
 */
@RestController
@RequestMapping("/admin/user-operation-log")
@Tag(name = "用户操作日志接口")
@RequiredArgsConstructor
public class UserOperationLogController {

    private final IUserOperationLogService userOperationLogService;

    @GetMapping("getStudentOperationLog/{type}")
    @Operation(summary = "获取学生活跃板块柱状图")
    public Result<List<OperationVo>> getStudentOperationLog(@PathVariable Integer type) {
        return Result.ok(userOperationLogService.getStudentOperationLog(type));
    }

    @GetMapping("getTeacherOperationLog/{type}")
    @Operation(summary = "获取教师活跃板块柱状图")
    public Result<List<OperationVo>> getTeacherOperationLog(@PathVariable Integer type) {
        return Result.ok(userOperationLogService.getTeacherOperationLog(type));
    }

}
