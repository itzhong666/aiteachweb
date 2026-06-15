package com.itzhong.server.admin.controller;

import com.itzhong.common.exception.TeachException;
import com.itzhong.common.result.Result;
import com.itzhong.common.utils.AliOssUtil;
import com.itzhong.model.dto.ClassInfoDto;
import com.itzhong.model.entity.ClassInfo;
import com.itzhong.server.admin.service.ClassManageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Objects;
import static com.itzhong.common.result.ResultCodeEnum.FILES_FORM_ERROR;


@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/admin/class")
@Tag(name = "课程大纲管理")
public class ClassManageController {

    private final ClassManageService classManageService;

    @Operation(summary = "向量化课件")
    @PostMapping("/vector/{id}")
    public Result uploadClass(@PathVariable Long id, MultipartFile file) {
        classManageService.uploadClass(id,file);
        return Result.ok();
    }

    @Operation(summary = "保存课件")
    @PostMapping("/save")
    public Result<Long> saveClass(@RequestBody ClassInfo classEntity) {
        return Result.ok(classManageService.saveClass(classEntity));
    }

    @Operation(summary = "更改课件")
    @PostMapping("/update")
    public Result updateClass(@RequestBody ClassInfoDto classInfoDto) {
        classManageService.updateClass(classInfoDto);
        return Result.ok();
    }

    @Operation(summary = "删除课件")
    @DeleteMapping("/delete/{id}")
    public Result deleteClass(@PathVariable Long id) {
        classManageService.removeResource(id);
        return Result.ok();
    }

    //TODO: 删除课件
    @Operation(summary = "批量删除课件")
    @DeleteMapping("/delete")
    public Result deleteByIds(List<Long> ids) {
        classManageService.removeByIds(ids);
        return Result.ok();
    }

    @PostMapping("/upload")
    @Operation(summary = "上传课件")
    public Result<String> upload(MultipartFile file) throws Exception{
        if (!Objects.equals(file.getContentType(), "application/vnd.openxmlformats-officedocument.wordprocessingml.document")
                && !Objects.equals(file.getContentType(), "application/pdf")
        && !Objects.equals(file.getContentType(), "application/msword")) {
            throw new TeachException(FILES_FORM_ERROR);
        }
        // 获取文件名
        String originalFilename = file.getOriginalFilename();
        // 上传文件
        String url = AliOssUtil.uploadFile(originalFilename,file.getInputStream());
        log.info("文件上传成功:{}",url);
        return Result.ok(url);
    }

}
