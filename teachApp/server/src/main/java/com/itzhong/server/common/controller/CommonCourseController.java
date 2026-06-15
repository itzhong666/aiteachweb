package com.itzhong.server.common.controller;

import com.itzhong.common.result.Result;
import com.itzhong.model.dto.ClassQuery;
import com.itzhong.model.vo.ClassInfoVo;
import com.itzhong.server.admin.service.ClassManageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RequestMapping("/common/class")
@RestController
@RequiredArgsConstructor
@Tag(name = "通用课件接口")
public class CommonCourseController {

    private final ClassManageService classManageService;

    @Operation(summary = "分页查询课程")
    @GetMapping("/page")
    public Result<List<ClassInfoVo>> pageClass(ClassQuery classQuery) {
        return Result.ok(classManageService.pageClass(classQuery));
    }

}
