package com.itzhong.server.common.controller;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itzhong.common.result.Result;
import com.itzhong.model.entity.Department;
import com.itzhong.model.entity.Major;
import com.itzhong.server.common.service.IMajorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * <p>
 * 大学专业信息表 前端控制器
 * </p>
 *
 * @author itzhong
 * @since 2025-05-26
 */
@RestController
@RequestMapping("/common/major")
@Tag(name = "大学专业信息管理")
@RequiredArgsConstructor
public class MajorController {

    private final IMajorService majorService;

    @Operation(summary = "分页查询专业列表")
    @GetMapping("/pageList")
    public Result<List<Major>> pageList( Integer departmentId,
                                        @RequestParam(defaultValue = "0") Integer currentPage,
                                        @RequestParam(defaultValue = "12") Integer pageSize){
        Page<Major> page = new Page<>(0, 12);
        Page<Major> majorPage = majorService.page(page,
                new LambdaQueryWrapper<Major>()
                        .eq(departmentId != null,Major::getDepartmentId,departmentId));
        List<Major> records = majorPage.getRecords();
        return Result.ok(records);
    }
}
