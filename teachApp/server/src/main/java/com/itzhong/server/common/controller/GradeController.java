package com.itzhong.server.common.controller;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itzhong.common.result.Result;
import com.itzhong.model.entity.Department;
import com.itzhong.model.entity.Grade;
import com.itzhong.server.common.service.IGradeService;
import com.itzhong.server.common.service.ISchoolService;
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
 * 年级信息表 前端控制器
 * </p>
 *
 * @author itzhong
 * @since 2025-05-26
 */
@RestController
@RequestMapping("/common/grade")
@Tag(name = "年级信息管理")
@RequiredArgsConstructor
public class GradeController {

    private final IGradeService gradeService;

    @Operation(summary = "分页查询年级列表")
    @GetMapping("/pageList")
    public Result<List<Grade>> pageList(Integer schoolType,
                                        @RequestParam(defaultValue = "0") Integer currentPage,
                                        @RequestParam(defaultValue = "12") Integer pageSize){
        Page<Grade> page = new Page<>(currentPage, pageSize);
        Page<Grade> gradePage = gradeService.page(page,
                new LambdaQueryWrapper<Grade>()
                        .eq(schoolType != null,Grade::getSchoolTypeId,schoolType));
        List<Grade> records = gradePage.getRecords();
        return Result.ok(records);
    }


}
