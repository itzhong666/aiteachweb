package com.itzhong.server.admin.controller;

import com.itzhong.common.result.Result;
import com.itzhong.model.dto.CourseQuery;
import com.itzhong.model.vo.CourseLessonPlanVo;
import com.itzhong.model.vo.CourseManageVo;
import com.itzhong.server.teacher.service.CourseLessonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/course")
@RequiredArgsConstructor
@Tag(name = "课件管理相关接口")
public class CourseManageController {

    private final CourseLessonService courseLessonService;

    @GetMapping("/page")
    @Operation(summary = "分页查看课件")
    public Result<List<CourseManageVo>> pageCourse(CourseQuery courseQuery) {
        return Result.ok(courseLessonService.adminPageCourse(courseQuery));
    }

    @GetMapping("/detail/{id}")
    @Operation(summary = "查看课件")
    public Result<CourseLessonPlanVo> detailCourse(@PathVariable Long id) {
        return Result.ok(courseLessonService.detailCourse(id));
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除课件")
    public Result deleteCourse(@PathVariable Long id) {
        courseLessonService.removeById(id);
        return Result.ok();
    }

    @PostMapping
    @Operation(summary = "导出课件")
    public Result<String> exportCourse(@RequestBody CourseQuery courseQuery ) {

        return Result.ok(courseLessonService.exportCourse(courseQuery));
    }
}
