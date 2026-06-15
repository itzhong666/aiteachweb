package com.itzhong.server.common.controller;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itzhong.common.result.Result;
import com.itzhong.model.entity.TeacherTitle;
import com.itzhong.server.common.service.ITeacherTitleService;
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
 * 教师职称信息表 前端控制器
 * </p>
 *
 * @author itzhong
 * @since 2025-05-26
 */
@RestController
@RequestMapping("/common/teacher-title")
@Tag(name = "教师职称信息管理")
@RequiredArgsConstructor
public class TeacherTitleController {

    private final ITeacherTitleService teacherTitleService;

    @Operation(summary = "查询教师职称列表")
    @GetMapping("/pageList")
    public Result<List<TeacherTitle>> pageList(@RequestParam(required = false) String titleName,
                                             @RequestParam(defaultValue = "0") Integer currentPage,
                                             @RequestParam(defaultValue = "12") Integer pageSize){
        Page<TeacherTitle> page = new Page<>(currentPage, pageSize);
        Page<TeacherTitle> teacherTitlePage = teacherTitleService.page(page,
                new LambdaQueryWrapper<TeacherTitle>()
                        .like(titleName != null,TeacherTitle::getTitleName,titleName));
        List<TeacherTitle> records = teacherTitlePage.getRecords();
        return Result.ok(records);
    }
}
