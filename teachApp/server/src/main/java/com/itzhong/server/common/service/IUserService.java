package com.itzhong.server.common.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.itzhong.model.dto.PasswordManageDto;
import com.itzhong.model.dto.StudentQuery;
import com.itzhong.model.dto.TeacherQuery;
import com.itzhong.model.entity.User;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author itzhong
 * @since 2025-05-22
 */
public interface IUserService extends IService<User> {

    List<User> getTeacherList(TeacherQuery teacherQuery);

    List<User> getStudentList(StudentQuery studentQuery);

    void updatePassword(PasswordManageDto passwordManageDto);
}
