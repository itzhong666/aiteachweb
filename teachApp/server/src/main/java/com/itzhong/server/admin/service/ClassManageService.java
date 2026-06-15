package com.itzhong.server.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.itzhong.model.dto.ClassInfoDto;
import com.itzhong.model.dto.ClassQuery;
import com.itzhong.model.entity.ClassInfo;
import com.itzhong.model.vo.ClassInfoVo;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ClassManageService extends IService<ClassInfo> {
    void uploadClass(Long id, MultipartFile file);

    Long saveClass(ClassInfo classEntity);

    void updateClass(ClassInfoDto classInfoDto);

    List<ClassInfoVo> pageClass(ClassQuery classQuery);

    void removeResource(Long id);
}
