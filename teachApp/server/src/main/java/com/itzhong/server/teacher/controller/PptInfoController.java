package com.itzhong.server.teacher.controller;


import com.itzhong.common.result.Result;
import com.itzhong.model.dto.GeneratePptDto;
import com.itzhong.model.dto.PptDto;
import com.itzhong.model.vo.PptInfoVo;
import com.itzhong.server.teacher.service.IPptInfoService;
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
 * @since 2025-07-12
 */
@RestController
@RequestMapping("/teacher/ppt-info")
@RequiredArgsConstructor
@Tag(name = "PPT信息管理")
public class PptInfoController {

    private final IPptInfoService pptInfoService;

    @PostMapping(value = "/generateDocument", produces = "text/html;charset=UTF-8")
    @Operation(summary = "生成PPT文档")
    public Flux<String> pptDocument(Long courseId,String need) {
        return pptInfoService.pptDocument(courseId,need);
    }

    @PostMapping("generatePPT")
    @Operation(summary = "生成PPT")
    public Result<String> generatePPT(@RequestBody GeneratePptDto generatePptDto) {
        return Result.ok(pptInfoService.generatePPT(generatePptDto));
    }

    @PostMapping("/savePPT")
    @Operation(summary = "保存PPT")
    public Result savePPT(@RequestBody PptDto pptDto) {
        pptInfoService.savePPT(pptDto);
        return Result.ok();
    }

    @DeleteMapping("{pptId}")
    @Operation(summary = "删除PPT")
    public Result deletePPT(@PathVariable Long pptId) {
        pptInfoService.removeById(pptId);
        return Result.ok();
    }

    @GetMapping
    @Operation(summary = "分页查询ppt")
    public Result<List<PptInfoVo>> getPPTList(@RequestParam(defaultValue = "0") Integer pageNum,
                                              @RequestParam(defaultValue = "10") Integer pageSize,
                                              Long subjectId,String name) {
        return Result.ok(pptInfoService.getPPTList(pageNum,pageSize,subjectId,name));
    }

}
