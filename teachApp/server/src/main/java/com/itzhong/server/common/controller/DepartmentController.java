package com.itzhong.server.common.controller;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itzhong.common.result.Result;
import com.itzhong.model.entity.Department;
import com.itzhong.server.common.service.IDepartmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 大学院系信息表 前端控制器
 * </p>
 *
 * @author itzhong
 * @since 2025-05-26
 */
@RestController
@RequestMapping("/common/department")
@Tag(name = "大学院系信息管理")
@RequiredArgsConstructor
public class DepartmentController {

    private final IDepartmentService departmentService;

    @Operation(summary = "分页查询院系列表")
    @GetMapping("/pageList")
    public Result<List<Department>> pageList(@RequestParam(required = false) String departmentName,
                                             @RequestParam(defaultValue = "0") Integer currentPage,
                                             @RequestParam(defaultValue = "12") Integer pageSize){
        Page<Department> page = new Page<>(currentPage, pageSize);
        Page<Department> departmentPage = departmentService.page(page,
                new LambdaQueryWrapper<Department>()
                        .like(departmentName != null,Department::getDepartmentName,departmentName));
        List<Department> records = departmentPage.getRecords();
        return Result.ok(records);
    }

}
