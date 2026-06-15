    package com.itzhong.server.common.controller;
    
    
    import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
    import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
    import com.itzhong.common.result.Result;
    import com.itzhong.model.entity.School;
    import com.itzhong.server.common.service.ISchoolService;
    import io.swagger.v3.oas.annotations.Operation;
    import io.swagger.v3.oas.annotations.tags.Tag;
    import lombok.RequiredArgsConstructor;
    import org.springframework.util.StringUtils;
    import org.springframework.web.bind.annotation.GetMapping;
    import org.springframework.web.bind.annotation.RequestMapping;
    
    import org.springframework.web.bind.annotation.RequestParam;
    import org.springframework.web.bind.annotation.RestController;
    
    import java.util.List;
    
    /**
     * <p>
     * 学校信息表 前端控制器
     * </p>
     *
     * @author itzhong
     * @since 2025-05-26
     */
    @RestController
    @RequestMapping("/common/school")
    @Tag(name = "学校信息管理")
    @RequiredArgsConstructor
    public class SchoolController {
    
        private final ISchoolService schoolService;
    
        @Operation(summary = "分页查询学校列表")
        @GetMapping("/pageList")
        public Result<List<School>> pageList(@RequestParam(required = false) String schoolName,
                                             @RequestParam(defaultValue = "0") Integer currentPage,
                                             @RequestParam(defaultValue = "10") Integer pageSize){
    
            Page<School> page = new Page<>(currentPage, pageSize);
            Page<School> schoolPage = schoolService.page(page,
                    new LambdaQueryWrapper<School>()
                            .like(StringUtils.hasText(schoolName),School::getSchoolName,schoolName));
            List<School> records = schoolPage.getRecords();
            return Result.ok(records);
        }
    
    }
