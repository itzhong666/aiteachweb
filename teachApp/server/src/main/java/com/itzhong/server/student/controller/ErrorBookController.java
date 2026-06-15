package com.itzhong.server.student.controller;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itzhong.common.exception.TeachException;
import com.itzhong.common.login.LoginUserHolder;
import com.itzhong.common.result.Result;
import com.itzhong.common.result.ResultCodeEnum;
import com.itzhong.model.entity.ErrorBook;
import com.itzhong.model.entity.Questions;
import com.itzhong.model.vo.ErrorBookVo;
import com.itzhong.server.student.service.IErrorBookService;
import com.itzhong.server.student.service.IQuestionsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/**
 * <p>
 * 错题本 前端控制器
 * </p>
 *
 * @author itzhong
 * @since 2025-07-07
 */
@RestController
@RequestMapping("/student/error-book")
@Tag(name = "学生错题本相关接口")
@RequiredArgsConstructor
public class ErrorBookController {

    private final IErrorBookService errorBookService;

    private final IQuestionsService questionsService;

    @PostMapping("/{questionId}")
    @Operation(summary = "添加错题")
    public Result insert(@PathVariable Long questionId){
        ErrorBook errorBook = new ErrorBook();
        errorBook.setQuestionId(questionId);
        errorBook.setUserId(LoginUserHolder.getLoginUser().getUserId());
        errorBookService.save(errorBook);
        return Result.ok();
    }
    @DeleteMapping("/{questionId}")
    @Operation(summary = "删除错题")
    public Result delete(@PathVariable Long questionId){
        if (questionId == null){
            throw new TeachException(ResultCodeEnum.SERVICE_ERROR);
        }
        errorBookService.remove(new LambdaQueryWrapper<ErrorBook>()
                .eq(ErrorBook::getQuestionId, questionId)
                .eq(ErrorBook::getUserId, LoginUserHolder.getLoginUser().getUserId()));
        return Result.ok();
    }

    @GetMapping
    @Operation(summary = "分页查询我的错题")
    public Result<List<ErrorBookVo>> pageErrorBook(@RequestParam(defaultValue = "0") Integer current
            , @RequestParam(defaultValue = "100") Integer pageSize, @RequestParam(required = false) Long subjectId
            , @RequestParam(required = false) Integer days, @RequestParam(required = false) String homeworkId){
        return Result.ok(errorBookService.pageErrorBook(subjectId,days,homeworkId));
    }

    @GetMapping("{questionId}")
    @Operation(summary = "查询错题")
    public Result<? extends Questions> get(@PathVariable Long questionId){
        return Result.ok(questionsService.getOneQuestion(questionId));
    }
}
