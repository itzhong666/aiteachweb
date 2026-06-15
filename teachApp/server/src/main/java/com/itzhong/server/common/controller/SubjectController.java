package com.itzhong.server.common.controller;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itzhong.common.result.Result;
import com.itzhong.model.entity.Subject;
import com.itzhong.server.common.service.ISubjectService;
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
 * 学科信息表 前端控制器
 * </p>
 *
 * @author itzhong
 * @since 2025-05-26
 */
@RestController
@RequestMapping("/common/subject")
@Tag(name = "学科信息管理")
@RequiredArgsConstructor
public class SubjectController {

    private final ISubjectService schoolService;

    @Operation(summary = "分页查询学科列表")
    @GetMapping("/pageList")
    public Result<List<Subject>> pageList(@RequestParam(required = false) String subjectName,
                                          @RequestParam(defaultValue = "0") Integer currentPage,
                                          @RequestParam(defaultValue = "10") Integer pageSize){

        Page<Subject> page = new Page<>(currentPage, pageSize);
        Page<Subject> subjectPage = schoolService.page(page,
                new LambdaQueryWrapper<Subject>()
                        .like(subjectName != null,Subject::getSubjectName,subjectName));
        List<Subject> records = subjectPage.getRecords();
        return Result.ok(records);
    }

}
