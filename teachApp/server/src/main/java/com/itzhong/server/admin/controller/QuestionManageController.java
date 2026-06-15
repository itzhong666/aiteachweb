package com.itzhong.server.admin.controller;

import com.itzhong.common.login.LoginUserHolder;
import com.itzhong.common.result.Result;
import com.itzhong.model.entity.Questions;
import com.itzhong.model.vo.HomeworkVo;
import com.itzhong.server.student.service.IQuestionsService;
import com.itzhong.server.teacher.service.IHomeworkService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/question")
@Tag(name = "题目管理")
@RequiredArgsConstructor
public class QuestionManageController {

    private final IQuestionsService questionService;

    private final IHomeworkService homeworkService;

    @GetMapping("page")
    @Operation(summary = "分页查看考核信息")
    public Result<List<HomeworkVo>> pageHomework(@RequestParam(defaultValue = "0") Integer current,
                                                 @RequestParam(defaultValue = "10") Integer pageSize,
                                                 Long subjectId) {
        return Result.ok(homeworkService.adminPageHomework(current, pageSize, subjectId));
    }

    @DeleteMapping("{homeworkId}")
    @Operation
    public Result deleteHomework(@PathVariable Long homeworkId) {
        homeworkService.removeById(homeworkId);
        return Result.ok();
    }

    @GetMapping("{id}")
    @Operation(summary = "获取问题信息")
    public Result<List<? extends Questions>> getQuestion(@PathVariable Long id){
        return Result.ok(questionService.getQuestions(id, LoginUserHolder.getLoginUser().getUserId()));
    }

    @GetMapping("getIds/{id}")
    @Operation(summary = "获取问题Ids")
    public Result<List<Long>> getQuestionIds(@PathVariable Long id){
        return Result.ok(questionService.listIds(id));
    }

    @PostMapping("export")
    @Operation(summary = "导出问题")
    public Result<String> exportQuestions(){
        return Result.ok(questionService.exportQuestions());
    }

}
