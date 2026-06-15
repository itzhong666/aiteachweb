package com.itzhong.server.common.controller;


import com.itzhong.common.result.Result;
import com.itzhong.model.dto.MyQuery;
import com.itzhong.model.vo.MyVo;
import com.itzhong.server.common.service.IStudentTeacherService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author itzhong
 * @since 2025-06-16
 */
@RestController
@RequestMapping("/common/TeacherAndStudent")
@Tag(name = "学生教师关系相关接口")
@RequiredArgsConstructor
public class StudentTeacherController {

    private final IStudentTeacherService studentTeacherService;

    //查询我的老师或学生
    @Operation(summary = "分页查询我的老师或学生")
    @GetMapping("/MyTeacherOrStudent")
    public  Result<List<? extends MyVo>> MyTeacherOrStudent(MyQuery myQuery){
        return Result.ok(studentTeacherService.MyTeacherOrStudent(myQuery));
    }

    @Operation(summary = "绑定我的老师或学生")
    @PostMapping("/AddMyTeacherOrStudent/{id}")
    public  Result AddMyTeacherOrStudent(@PathVariable Long id){
        studentTeacherService.addMyTeacherOrStudent(id);
        return Result.ok();
    }

    @Operation(summary = "取消绑定我的老师或学生")
    @DeleteMapping("/DeleteMyTeacherOrStudent/{id}")
    public  Result DeleteMyTeacherOrStudent(@PathVariable Long id){
        studentTeacherService.deleteMyTeacherOrStudent (id);
        return Result.ok();
    }

    @Operation(summary = "批量取消绑定我的老师或学生")
    @DeleteMapping("/DeleteMyTeacherOrStudent")
    public  Result DeleteMyTeacherOrStudentByIds(List<Long> ids){
        studentTeacherService.deleteMyTeacherOrStudentByIds (ids);
        return Result.ok();
    }

    @Operation(summary = "查看老师或学生列表")
    @PostMapping("/TeacherOrStudentList")
    public Result<List<? extends MyVo>> TeacherOrStudentList(@RequestParam(required = false) String workId){
        List<? extends MyVo> list = studentTeacherService.TeacherOrStudentList(workId);
        return Result.ok(list);
    }
}
