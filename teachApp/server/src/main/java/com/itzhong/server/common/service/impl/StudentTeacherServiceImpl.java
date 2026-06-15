package com.itzhong.server.common.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itzhong.common.exception.TeachException;
import com.itzhong.common.login.LoginUserHolder;
import com.itzhong.common.result.ResultCodeEnum;
import com.itzhong.model.dto.MyQuery;
import com.itzhong.model.entity.StudentAndTeacher;
import com.itzhong.model.entity.User;
import com.itzhong.model.enums.RoleEnum;
import com.itzhong.model.vo.MyStudentVo;
import com.itzhong.model.vo.MyTeacherVo;
import com.itzhong.model.vo.MyVo;
import com.itzhong.server.common.mapper.StudentTeacherMapper;
import com.itzhong.server.common.service.*;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

import static com.itzhong.common.result.ResultCodeEnum.SERVICE_ERROR;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author itzhong
 * @since 2025-06-16
 */
@Service
@RequiredArgsConstructor
public class StudentTeacherServiceImpl extends ServiceImpl<StudentTeacherMapper, StudentAndTeacher> implements IStudentTeacherService {

    private final IUserService userService;

    private final IMajorService majorService;

    private final ISubjectService subjectService;

    private final ISchoolService schoolService;

    @Override
    public  List<? extends MyVo> MyTeacherOrStudent(MyQuery myQuery) {
        Long id = LoginUserHolder.getLoginUser().getUserId();
        User user = userService.getById(id);
        Page<User> page = new Page<>(myQuery.getCurrent(), myQuery.getSize());

        // 教师
        if (user.getRoleId().getCode() ==1){
            List<StudentAndTeacher> list = list(new LambdaQueryWrapper<StudentAndTeacher>()
                    .eq(user.getId() != null, StudentAndTeacher::getTeacherId, user.getId()));
            ArrayList<Long> studentIds = new ArrayList<>();
            for (StudentAndTeacher studentAndTeacher : list) {
                studentIds.add(studentAndTeacher.getStudentId());
            }
            if (CollectionUtil.isEmpty(studentIds)){
                return new ArrayList<MyStudentVo>();
            }
            Page<User> page1 = userService.page(page, new LambdaQueryWrapper<User>()
                    .in(CollectionUtil.isNotEmpty(studentIds),User::getId, studentIds)
                    .like(myQuery.getRealName() != null,User::getRealName, myQuery.getRealName())
                    .eq(myQuery.getMajorId() != null,User::getMajorId, myQuery.getMajorId())
                    .eq(myQuery.getSubjectId() != null,User::getSubjectId, myQuery.getSubjectId()));
            List<User> users = page1.getRecords();
            ArrayList<MyStudentVo> myStudentVos = new ArrayList<>();
            for (User user1 : users) {
                MyStudentVo myStudentVo = BeanUtil.copyProperties(user1, MyStudentVo.class);
                myStudentVo.setSchoolName(schoolService.getById(user1.getSchoolId()).getSchoolName());
                myStudentVo.setMajorName(majorService.getById(user1.getMajorId()).getMajorName());
                myStudentVos.add(myStudentVo);
            }
            return myStudentVos;
        }
        // 学生
        if (user.getRoleId().getCode() ==2){
            List<StudentAndTeacher> list = list(new LambdaQueryWrapper<StudentAndTeacher>()
                    .eq(user.getId() != null, StudentAndTeacher::getStudentId, user.getId()));
            ArrayList<Long> teacherIds = new ArrayList<>();
            for (StudentAndTeacher studentAndTeacher : list) {
                teacherIds.add(studentAndTeacher.getTeacherId());
            }
            if (CollectionUtil.isEmpty(teacherIds)){
                return new ArrayList<MyTeacherVo>();
            }
            Page<User> page1 = userService.page(page, new LambdaQueryWrapper<User>()
                    .in(CollectionUtil.isNotEmpty(teacherIds),User::getId, teacherIds)
                    .like(myQuery.getRealName() != null,User::getRealName, myQuery.getRealName())
                    .eq(myQuery.getMajorId() != null,User::getMajorId, myQuery.getMajorId())
                    .eq(myQuery.getSubjectId() != null,User::getSubjectId, myQuery.getSubjectId()));
            List<User> users = page1.getRecords();
            ArrayList<MyTeacherVo> myTeacherVos = new ArrayList<>();
            for (User user1 : users) {
                MyTeacherVo myTeacherVo = BeanUtil.copyProperties(user1, MyTeacherVo.class);
                myTeacherVo.setSubjectName(subjectService.getById(user1.getSubjectId()).getSubjectName());
                myTeacherVo.setSchoolName(schoolService.getById(user1.getSchoolId()).getSchoolName());
                myTeacherVos.add(myTeacherVo);
            }
            return myTeacherVos;
        }
        throw new TeachException(SERVICE_ERROR);
    }

    @Override
    public void addMyTeacherOrStudent(Long id) {
        Long userId = LoginUserHolder.getLoginUser().getUserId();
        User user = userService.getById(userId);

        // 教师
        if (user.getRoleId().getCode() ==1){
            StudentAndTeacher studentAndTeacher = new StudentAndTeacher();
            studentAndTeacher.setStudentId(id);
            studentAndTeacher.setTeacherId(userId);
            StudentAndTeacher one = getOne(new LambdaQueryWrapper<StudentAndTeacher>()
                    .eq(StudentAndTeacher::getStudentId, id)
                    .eq(StudentAndTeacher::getTeacherId, userId));
            if (one != null){
                throw new TeachException(ResultCodeEnum.MY_STUDENT_EXIST);
            }
            save(studentAndTeacher);
            return;
        }
        // 学生
        if (user.getRoleId().getCode() ==2){
             StudentAndTeacher studentAndTeacher = new StudentAndTeacher();
             studentAndTeacher.setStudentId(userId);
             studentAndTeacher.setTeacherId(id);
            StudentAndTeacher one = getOne(new LambdaQueryWrapper<StudentAndTeacher>()
                    .eq(StudentAndTeacher::getStudentId, userId)
                    .eq(StudentAndTeacher::getTeacherId, id));
            if (one != null) {
                throw new TeachException(ResultCodeEnum.MY_TEACHER_EXIST);
            }
             save(studentAndTeacher);
             return;
        }
        throw new TeachException(SERVICE_ERROR);
    }

    @Override
    public void deleteMyTeacherOrStudent(Long id) {
        Long userId = LoginUserHolder.getLoginUser().getUserId();
        User user = userService.getById(userId);

        // 教师
        if (user.getRoleId().getCode() ==1){
            boolean remove = remove(new LambdaQueryWrapper<StudentAndTeacher>()
                    .eq(StudentAndTeacher::getStudentId, id)
                    .eq(StudentAndTeacher::getTeacherId, userId));
            if (!remove) throw new TeachException(SERVICE_ERROR);
            return;
        }
        // 学生
        if (user.getRoleId().getCode() ==2){
            boolean remove = remove(new LambdaQueryWrapper<StudentAndTeacher>()
                    .eq(StudentAndTeacher::getTeacherId, id)
                    .eq(StudentAndTeacher::getStudentId, userId));
            if (!remove) throw new TeachException(SERVICE_ERROR);
        }
    }

    @Override
    public void deleteMyTeacherOrStudentByIds(List<Long> ids) {
        Long userId = LoginUserHolder.getLoginUser().getUserId();
        User user = userService.getById(userId);

        // 教师
        if (user.getRoleId().getCode() ==1){
            boolean remove = remove(new LambdaQueryWrapper<StudentAndTeacher>()
                    .eq(StudentAndTeacher::getTeacherId, userId)
                    .in(StudentAndTeacher::getStudentId, ids));
            if (!remove) throw new TeachException(SERVICE_ERROR);
        }
        // 学生
        if (user.getRoleId().getCode() ==2){
            remove(new LambdaQueryWrapper<StudentAndTeacher>()
                    .eq(StudentAndTeacher::getStudentId, userId)
                    .in(StudentAndTeacher::getTeacherId, ids));
        }
    }

    @Override
    public List<Long> MyStudentIds(Long userId) {
        return list(new LambdaQueryWrapper<StudentAndTeacher>()
                .eq(StudentAndTeacher::getTeacherId, userId))
                .stream().map(StudentAndTeacher::getStudentId).toList();
    }

    @Override
    public  List<? extends MyVo> TeacherOrStudentList(String workId) {
        Long id = LoginUserHolder.getLoginUser().getUserId();
        User user = userService.getById(id);
        if (user.getSchoolId() == null){
            throw new TeachException(ResultCodeEnum.SCHOOL_NOT_EXIST);
        }
        // 教师
        if (user.getRoleId().getCode() ==1){
            List<User> list = userService.list(new LambdaQueryWrapper<User>()
                    .like(StringUtils.hasText(workId), User::getWorkId, workId)
                    .eq(User::getSchoolId, user.getSchoolId())
                    .eq(User::getRoleId,RoleEnum.STUDENT));
            ArrayList<MyStudentVo> myStudentVos = new ArrayList<>();
            for (User user1 : list) {
                MyStudentVo myStudentVo = new MyStudentVo();
                myStudentVo.setId(user1.getId());
                myStudentVo.setRealName(user1.getRealName());
                myStudentVo.setWorkId(user1.getWorkId());
                myStudentVo.setMajorName(majorService.getById(user1.getMajorId()).getMajorName());
                myStudentVos.add(myStudentVo);
            }
            return myStudentVos;
        }
        // 学生
        if (user.getRoleId().getCode() ==2){
            List<User> list = userService.list(new LambdaQueryWrapper<User>()
                    .like(StringUtils.hasText(workId), User::getWorkId, workId)
                    .eq(User::getSchoolId, user.getSchoolId())
                    .eq(User::getRoleId,RoleEnum.TEACHER));
            ArrayList<MyTeacherVo> myTeacherVos = new ArrayList<>();
            for (User user1 : list) {
                MyTeacherVo myTeacher = new MyTeacherVo();
                myTeacher.setId(user1.getId());
                myTeacher.setRealName(user1.getRealName());
                myTeacher.setWorkId(user1.getWorkId());
                myTeacher.setSubjectName(subjectService.getById(user1.getSubjectId()).getSubjectName());
                myTeacherVos.add(myTeacher);
            }
            return myTeacherVos;
        }
        throw new TeachException(SERVICE_ERROR);
    }
}
