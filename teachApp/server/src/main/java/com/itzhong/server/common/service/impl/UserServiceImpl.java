package com.itzhong.server.common.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itzhong.common.exception.TeachException;
import com.itzhong.model.dto.PasswordManageDto;
import com.itzhong.model.dto.StudentQuery;
import com.itzhong.model.dto.TeacherQuery;
import com.itzhong.model.entity.User;
import com.itzhong.model.enums.RoleEnum;
import com.itzhong.server.common.mapper.UserMapper;
import com.itzhong.server.common.service.IUserService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

import static com.itzhong.common.result.ResultCodeEnum.PASSWORD_UNLIKE_ERROR;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author itzhong
 * @since 2025-05-22
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {


    @Override
    public List<User> getTeacherList(TeacherQuery teacherQuery) {
        Page<User> page = new Page<>(teacherQuery.getCurrent(), teacherQuery.getPageSize());
        Page<User> page1 = page(page, new LambdaQueryWrapper<User>()
                .eq(User::getRoleId,  RoleEnum.TEACHER)
                .eq(teacherQuery.getSubjectId() != null, User::getSubjectId, teacherQuery.getSubjectId())
                .like(StringUtils.hasText(teacherQuery.getRealName()), User::getRealName, teacherQuery.getRealName())
                .like(StringUtils.hasText(teacherQuery.getWorkId()), User::getWorkId, teacherQuery.getWorkId()));
        return page1.getRecords();
    }

    @Override
    public List<User> getStudentList(StudentQuery studentQuery) {
        Page<User> userPage = new Page<>(studentQuery.getCurrent(), studentQuery.getPageSize());
        Page<User> page = page(userPage, new LambdaQueryWrapper<User>()
                .eq(User::getRoleId, RoleEnum.STUDENT)
                .eq(studentQuery.getDepartmentId() != null, User::getDepartmentId, studentQuery.getDepartmentId())
                .eq(studentQuery.getMajorId() != null, User::getMajorId, studentQuery.getMajorId())
                .like(StringUtils.hasText(studentQuery.getRealName()), User::getRealName, studentQuery.getRealName())
                .like(StringUtils.hasText(studentQuery.getWorkId()), User::getWorkId, studentQuery.getWorkId())
        );
        return page.getRecords();
    }

    @Override
    public void updatePassword(PasswordManageDto passwordManageDto) {
        if (!passwordManageDto.getNewPassword().equals(passwordManageDto.getConfirmPassword())){
            throw new TeachException(PASSWORD_UNLIKE_ERROR);
        }
        update(new LambdaUpdateWrapper<User>()
                .eq(User::getId, passwordManageDto.getUserId())
                .set(User::getPasswordHash, DigestUtils.md5Hex(passwordManageDto.getNewPassword())));
    }
}
