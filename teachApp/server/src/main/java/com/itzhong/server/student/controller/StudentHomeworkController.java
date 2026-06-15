package com.itzhong.server.student.controller;


import cn.hutool.core.bean.BeanUtil;
import com.itzhong.common.result.Result;
import com.itzhong.model.dto.HomeworkDto;
import com.itzhong.model.dto.StudentHomeworkDto;
import com.itzhong.model.vo.HomeworkVo;
import com.itzhong.server.teacher.service.IHomeworkService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 作业信息表 前端控制器
 * </p>
 *
 * @author itzhong
 * @since 2025-06-18
 */
@RestController
@RequestMapping("/student/homework")
@Tag(name = "学生考核信息相关接口")
@RequiredArgsConstructor
public class StudentHomeworkController {

    private final IHomeworkService homeworkService;

    @GetMapping("page")
    @Operation(summary = "学生分页查看考核信息")
    public Result<List<HomeworkVo>> pageHomework(@RequestParam(defaultValue = "0") Integer current,
                                                 @RequestParam(defaultValue = "100") Integer pageSize,
                                                 Long subjectId, String name) {
        return homeworkService.studentHomework(current, pageSize, subjectId, name);
    }

    @PostMapping
    @Operation(summary = "学生创建题库")
    public Result createHomework(@RequestBody StudentHomeworkDto homeworkDto) {
        HomeworkDto homeworkDto1 = BeanUtil.copyProperties(homeworkDto, HomeworkDto.class);
        homeworkService.addHomework(homeworkDto1);
        return Result.ok();
    }

    @PutMapping
    @Operation(summary = "更改题库信息")
    public Result updateHomework(@RequestBody StudentHomeworkDto homeworkDto){
        HomeworkDto homeworkDto1 = BeanUtil.copyProperties(homeworkDto, HomeworkDto.class);
        homeworkService.updateHomework(homeworkDto1);
        return Result.ok();
    }

    @DeleteMapping("{id}")
    @Operation(summary = "删除题库")
    public Result deleteHomework(@PathVariable Long id){
        homeworkService.removeById(id);
        return Result.ok();
    }

    @GetMapping("pageMy")
    @Operation(summary = "学生分页查看自己题库")
    public Result<List<HomeworkVo>> pageMyHomework(@RequestParam(defaultValue = "0") Integer current,
                                                 @RequestParam(defaultValue = "100") Integer pageSize,
                                                 Long subjectId, String name) {
        return homeworkService.studentMyHomework(current, pageSize, subjectId, name);
    }


}
