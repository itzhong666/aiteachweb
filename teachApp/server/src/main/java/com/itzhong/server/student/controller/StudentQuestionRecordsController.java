package com.itzhong.server.student.controller;


import com.itzhong.common.login.LoginUserHolder;
import com.itzhong.common.result.Result;
import com.itzhong.model.dto.StudentQuestionRecordsDto;
import com.itzhong.model.entity.StudentQuestionRecords;
import com.itzhong.server.student.service.AnalyzeService;
import com.itzhong.server.student.service.IStudentQuestionRecordsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;
/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author itzhong
 * @since 2025-06-19
 */
@RestController
@RequestMapping("/student/question-records")
@Tag(name = "学生答题记录相关接口")
@RequiredArgsConstructor
public class StudentQuestionRecordsController {

    private final IStudentQuestionRecordsService studentQuestionRecordsService;

    private final AnalyzeService analyzeService;

    @PostMapping("/save")
    @Operation(summary = "保存答题记录")
    public Result saveRecord(@RequestBody List<StudentQuestionRecordsDto> studentQuestionRecordsDtos){
        studentQuestionRecordsService.saveRecord(studentQuestionRecordsDtos);
        return Result.ok();
    }

    @GetMapping("{id}")
    @Operation(summary = "查询答题记录")
    public Result<List<StudentQuestionRecords>> getRecord(@PathVariable Long id){
        return Result.ok(studentQuestionRecordsService.getRecord(id, LoginUserHolder.getLoginUser().getUserId()));
    }

    @PostMapping(value = "{questionId}", produces = "text/html;charset=UTF-8")
    @Operation(summary = "获取做题解析")
    public Flux<String> analyze(@PathVariable Long questionId){
        return analyzeService.analyze(questionId);
    }


}
