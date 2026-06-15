package com.itzhong.server.common.controller;

import com.itzhong.common.login.LoginUserHolder;
import com.itzhong.common.result.Result;
import com.itzhong.model.entity.Questions;
import com.itzhong.server.student.service.IQuestionsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "问题相关接口")
@RestController
@RequestMapping("/common/question")
@RequiredArgsConstructor
public class QuestionController {

    private final IQuestionsService questionService;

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
}
