package com.itzhong.server.common.controller;

import com.itzhong.common.result.Result;
import com.itzhong.common.utils.AliOssUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import java.util.UUID;

@Slf4j
@RestController
@Tag(name = "上传文件")
@RequestMapping("/common")
public class FileController {

    @PostMapping("/upload")
    @Operation(summary = "上传文件")
    public Result<String> upload(MultipartFile file) throws Exception{
        // 获取文件名
        String originalFilename = file.getOriginalFilename();
        //保证文件名唯一，防止覆盖
        String fileName = UUID.randomUUID().toString()+originalFilename.substring(originalFilename.lastIndexOf("."));
        // 上传文件
        String url = AliOssUtil.uploadFile(fileName,file.getInputStream());
        log.info("文件上传成功:{}",url);
        return Result.ok(url);
    }
}
