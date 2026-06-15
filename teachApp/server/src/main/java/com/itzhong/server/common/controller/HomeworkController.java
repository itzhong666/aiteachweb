package com.itzhong.server.common.controller;


import com.itzhong.common.result.Result;
import com.itzhong.model.entity.Homework;
import com.itzhong.model.vo.HomeworkDetailVo;
import com.itzhong.server.teacher.service.IHomeworkService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;



/**
 * <p>
 * 作业信息表 前端控制器
 * </p>
 *
 * @author itzhong
 * @since 2025-06-18
 */
@RestController
@RequestMapping("/common/homework")
@Tag(name = "公共考核信息管理")
@RequiredArgsConstructor
public class HomeworkController {

    private final IHomeworkService homeworkService;

    @GetMapping("{id}")
    @Operation(summary = "查看作业详情")
    public Result<HomeworkDetailVo> getHomework(@PathVariable Long id){
        return Result.ok(homeworkService.getHomeworkDetail(id));
    }
}
