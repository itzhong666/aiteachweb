
package com.itzhong.server.common.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itzhong.common.exception.TeachException;
import com.itzhong.common.login.LoginUserHolder;
import com.itzhong.model.dto.PassWordDto;
import com.itzhong.model.dto.StudentDto;
import com.itzhong.model.dto.TeacherDto;
import com.itzhong.model.dto.UserInfoDto;
import com.itzhong.model.entity.Department;
import com.itzhong.model.entity.User;
import com.itzhong.model.vo.StudentInfo;
import com.itzhong.model.vo.TeacherInfo;
import com.itzhong.model.vo.UserInfoVo;
import com.itzhong.server.common.mapper.UserInfoMapper;
import com.itzhong.server.common.service.*;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import static com.itzhong.common.result.ResultCodeEnum.*;

/**
 * UserInfoService实现类，提供用户信息的相关操作
 */
@Service
public class UserInfoServiceImpl extends ServiceImpl<UserInfoMapper,UserInfoVo> implements UserInfoService {

    @Autowired
    private IUserService userService;
    @Autowired
    private IDepartmentService departmentService;
    @Autowired
    private IMajorService majorService;
    @Autowired
    private ISchoolService schoolService;
    @Autowired
    private IGradeService gradeService;
    @Autowired
    private ISubjectService subjectService;
    @Autowired
    private ITeacherTitleService teacherTitleService;

    /**
     * 根据用户角色获取用户信息
     *
     * @return 根据用户角色返回TeacherInfo或StudentInfo实例
     * @throws TeachException 如果用户不存在或角色ID无效，则抛出异常
     */
    @Override
    public <T extends UserInfoVo> T getUserInfo() {
        // 获取当前登录用户的ID
        Long id = LoginUserHolder.getLoginUser().getUserId();
        // 根据ID查询用户信息
        User user = userService.getOne(new LambdaQueryWrapper<User>().eq(User::getId, id));
        // 检查用户是否存在和角色ID是否有效
        if (user == null || user.getRoleId() == null || user.getRoleId().getCode() == 0){
            throw new TeachException(SERVICE_ERROR);
        }
        // 教师
        if (user.getRoleId().getCode() ==1){
            TeacherInfo teacherInfo = BeanUtil.copyProperties(user, TeacherInfo.class);
            fill(user, teacherInfo);
            if (user.getSubjectId() != null) teacherInfo.setSubjectName(subjectService.getById(user.getSubjectId()).getSubjectName());
            if (user.getTeacherTitleId() != null) teacherInfo.setTeacherTitleName(teacherTitleService.getById(user.getTeacherTitleId()).getTitleName());
            return (T) teacherInfo;
        }
        // 学生
        if (user.getRoleId().getCode() ==2){
            StudentInfo studentInfo = BeanUtil.copyProperties(user, StudentInfo.class);
            fill(user, studentInfo);
            if (user.getGradeId() != null) studentInfo.setGradeName(gradeService.getById(user.getGradeId()).getGradeName());
            return (T) studentInfo;
        }
        // 如果角色ID不是教师或学生，则抛出异常
        throw new TeachException(SERVICE_ERROR);
    }

    /**
     * 更新用户信息
     *
     * @param userInfoDto 用户信息DTO，可以是TeacherInfo或StudentInfo的实例
     * @throws TeachException 如果用户不存在或角色ID无效，则抛出异常
     */
    @Override
    public <T extends UserInfoDto> void updateUserInfo(T userInfoDto) {
        // 获取当前登录用户的ID
        Long id = LoginUserHolder.getLoginUser().getUserId();
        // 根据ID查询用户信息
        User user = userService.getOne(new LambdaQueryWrapper<User>().eq(User::getId, id));
        // 检查用户是否存在和角色ID是否有效
        if (user == null || user.getRoleId() == null || user.getRoleId().getCode() == 0){
            throw new TeachException(SERVICE_ERROR);
        }
        // 根据用户角色更新用户信息
        // 教师
        if (user.getRoleId().getCode() ==1){
            TeacherDto teacherDto = BeanUtil.copyProperties(userInfoDto, TeacherDto.class);
            User user1 = BeanUtil.copyProperties(teacherDto, User.class);
            user1.setId(user.getId());
            userService.update(buildUpdateWrapper(user1));
            return;
        }
        // 学生
        if (user.getRoleId().getCode() ==2){
            StudentDto studentDto = BeanUtil.copyProperties(userInfoDto, StudentDto.class);
            User user1 = BeanUtil.copyProperties(studentDto, User.class);
            user1.setId(user.getId());
            userService.update(buildUpdateWrapper(user1));
            return;
        }
        // 如果角色ID不是教师或学生，则抛出异常
        throw new TeachException(SERVICE_ERROR);
    }

    /**
     * 重置用户密码
     *
     * 此方法用于验证用户提交的新密码和确认密码是否一致，并检查密码长度是否符合要求
     *
     * @param passWordDto 包含用户ID、新密码和确认密码的DTO对象
     * @throws TeachException 如果新密码和确认密码不一致，或密码长度不符合要求，则抛出异常
     */
    @Override
    public void resetPassword(PassWordDto passWordDto) {
        // 检查新密码和确认密码是否一致
        if (!passWordDto.getNewPassword().equals(passWordDto.getConfirmPassword())){
            throw new TeachException(PASSWORD_UNLIKE_ERROR);
        }
        // 检查新密码是否为空，以及长度是否在6到16个字符之间
        if (!StringUtils.hasText(passWordDto.getNewPassword()) || passWordDto.getNewPassword().length()<6 || passWordDto.getNewPassword().length()>16){
            throw new TeachException(PASSWORD_LENGTH_ERROR);
        }
        // 更新用户密码，使用MD5加密新密码
        userService.update(new LambdaUpdateWrapper<User>()
                .eq(User::getId, LoginUserHolder.getLoginUser().getUserId())
                .set(User::getPasswordHash, DigestUtils.md5Hex(passWordDto.getNewPassword())));
    }


    //填充公共字段
    private <T extends UserInfoVo> void fill(User user,  T userInfo){
        if (user.getDepartmentId() != null){
            Department department = departmentService.getById(user.getDepartmentId());
            String departmentName = department.getDepartmentName();
            userInfo.setDepartmentName(departmentName);
        }
        if (user.getMajorId() != null) userInfo.setMajorName(majorService.getById(user.getMajorId()).getMajorName());
        if (user.getSchoolId() != null) userInfo.setSchoolName(schoolService.getById(user.getSchoolId()).getSchoolName());
        if (user.getSchoolId() != null) userInfo.setSchoolType(schoolService.getById(user.getSchoolId()).getSchoolType());
    }

    private LambdaUpdateWrapper<User> buildUpdateWrapper(User user) {
        return new LambdaUpdateWrapper<User>()
                .eq(User::getId, user.getId())
                .set(StringUtils.hasText(user.getWorkId()), User::getWorkId, user.getWorkId())
                .set(StringUtils.hasText(user.getUsername()), User::getUsername, user.getUsername())
                .set(StringUtils.hasText(user.getRealName()), User::getRealName, user.getRealName())
                .set( StringUtils.hasText(user.getEmail()), User::getEmail, user.getEmail())
                .set(StringUtils.hasText(user.getAvatarUrl()), User::getAvatarUrl, user.getAvatarUrl())
                .set(user.getGenderId() != null, User::getGenderId, user.getGenderId())
                .set(user.getDepartmentId() != null,User::getDepartmentId, user.getDepartmentId())
                .set(user.getMajorId() != null,User::getMajorId, user.getMajorId())
                .set(user.getSchoolId() != null,User::getSchoolId, user.getSchoolId())
                .set(user.getGradeId() != null,User::getGradeId, user.getGradeId())
                .set(user.getSubjectId() != null,User::getSubjectId, user.getSubjectId())
                .set(user.getTeacherTitleId() != null,User::getTeacherTitleId, user.getTeacherTitleId())
                .set(StringUtils.hasText(user.getStudentClass()),User::getStudentClass, user.getStudentClass());
    }
}