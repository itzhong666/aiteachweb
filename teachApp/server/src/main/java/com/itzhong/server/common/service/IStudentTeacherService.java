package com.itzhong.server.common.service;

import com.itzhong.model.dto.MyQuery;
import com.itzhong.model.entity.StudentAndTeacher;
import com.itzhong.model.vo.MyVo;

import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author itzhong
 * @since 2025-06-16
 */
public interface IStudentTeacherService extends IService<StudentAndTeacher> {

     List<? extends MyVo> MyTeacherOrStudent(MyQuery myQuery);

    void addMyTeacherOrStudent(Long id);

    void deleteMyTeacherOrStudent(Long id);

    void deleteMyTeacherOrStudentByIds(List<Long> ids);

    List<Long> MyStudentIds(Long userId);

    List<? extends MyVo> TeacherOrStudentList(String workId);
}
