package com.itzhong.server.teacher.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itzhong.common.exception.TeachException;
import com.itzhong.common.login.LoginUserHolder;
import com.itzhong.common.result.Result;
import com.itzhong.common.result.ResultCodeEnum;
import com.itzhong.model.dto.HomeworkDto;
import com.itzhong.model.entity.*;
import com.itzhong.model.vo.HomeworkDetailVo;
import com.itzhong.model.vo.HomeworkVo;
import com.itzhong.server.admin.service.ClassManageService;
import com.itzhong.server.common.mapper.StudentTeacherMapper;
import com.itzhong.server.common.service.ISubjectService;
import com.itzhong.server.common.service.IUserService;
import com.itzhong.server.student.mapper.QuestionsMapper;
import com.itzhong.server.student.mapper.StudentQuestionRecordsMapper;
import com.itzhong.server.teacher.mapper.HomeworkMapper;
import com.itzhong.server.teacher.service.IHomeworkService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 作业信息表 服务实现类
 * </p>
 *
 * @author itzhong
 * @since 2025-06-18
 */
@Service
@RequiredArgsConstructor
public class HomeworkServiceImpl extends ServiceImpl<HomeworkMapper, Homework> implements IHomeworkService {

    private final ISubjectService subjectService;

    private final StudentTeacherMapper studentTeacherMapper;

    private final IUserService userService;

    private final ClassManageService classManageService;

    private final StudentQuestionRecordsMapper studentQuestionRecordsMapper;

    private final QuestionsMapper questionsMapper;

    @Override
    public Result<List<HomeworkVo>> pageHomework(Integer current, Integer pageSize, Long subjectId, String name) {
        Page<Homework> homeworkPage = new Page<>(current,pageSize);
        Page<Homework> page = page(homeworkPage, new LambdaQueryWrapper<Homework>()
                .eq(subjectId != null, Homework::getSubjectId, subjectId)
                .like(name != null, Homework::getName, name)
                .eq(Homework::getPublisherId, LoginUserHolder.getLoginUser().getUserId()));
        List<Homework> records = page.getRecords();
        ArrayList<HomeworkVo> homeworkVos = new ArrayList<>();
        for (Homework record : records) {
            HomeworkVo homeworkVo = new HomeworkVo();
            homeworkVo.setId(record.getId());
            homeworkVo.setName(record.getName());
            homeworkVo.setSubjectName(subjectService.getById(record.getSubjectId()).getSubjectName());
            homeworkVo.setTime(record.getTime());
            homeworkVo.setScore(record.getScore());
            homeworkVo.setStatus(record.getStatus());
            homeworkVos.add(homeworkVo);
        }
        return Result.ok(homeworkVos);
    }

    @Override
    public void addHomework(HomeworkDto homeworkDto) {
        Homework homework = BeanUtil.copyProperties(homeworkDto, Homework.class);
        homework.setPublisherId(LoginUserHolder.getLoginUser().getUserId());
        User user = userService.getById(homework.getPublisherId());
        if (user.getRoleId().getCode() == 1) { homework.setStatus(0);}
        boolean save = save(homework);
        if (!save) {
            throw new TeachException(ResultCodeEnum.SAVE_ERROR);
        }
    }

    @Override
    public Result<List<HomeworkVo>> studentHomework(Integer current, Integer pageSize, Long subjectId, String name) {
        Long userId = LoginUserHolder.getLoginUser().getUserId();
        List<StudentAndTeacher> studentAndTeachers = studentTeacherMapper.selectList(new LambdaQueryWrapper<StudentAndTeacher>()
                .eq(StudentAndTeacher::getStudentId, userId));
        List<Long> teacherIds = new ArrayList<>();
        for (StudentAndTeacher studentAndTeacher : studentAndTeachers) {
            teacherIds.add(studentAndTeacher.getTeacherId());
        }
        Page<Homework> homeworkPage = new Page<>(current,pageSize);
        Page<Homework> page = page(homeworkPage, new LambdaQueryWrapper<Homework>()
                .eq(subjectId != null, Homework::getSubjectId, subjectId)
                .like(name != null, Homework::getName, name)
                .in(CollectionUtil.isNotEmpty(teacherIds),Homework::getPublisherId, teacherIds)
                .eq(Homework::getStatus, 1));
        List<Homework> records = page.getRecords();
        ArrayList<HomeworkVo> homeworkVos = new ArrayList<>();
        for (Homework record : records) {
            HomeworkVo homeworkVo = new HomeworkVo();
            homeworkVo.setId(record.getId());
            homeworkVo.setName(record.getName());
            if (record.getSubjectId() != null)homeworkVo.setSubjectName(subjectService.getById(record.getSubjectId()).getSubjectName());
            homeworkVo.setTime(record.getTime());
            homeworkVo.setScore(record.getScore());
            List<Questions> questions = questionsMapper.selectList(new LambdaQueryWrapper<Questions>().eq(Questions::getHomeworkId, record.getId()));
            if (questions.isEmpty()){
                homeworkVo.setStatus(1);
            } else {
                List<Long> list = questions.stream().map(Questions::getId).toList();
                List<StudentQuestionRecords> studentQuestionRecords = studentQuestionRecordsMapper.selectList(new LambdaQueryWrapper<StudentQuestionRecords>()
                    .in(StudentQuestionRecords::getQuestionId, list));
            if (studentQuestionRecords.isEmpty()){
                homeworkVo.setStatus(1);
            } else {
                homeworkVo.setStatus(0);
            }
                }
            homeworkVos.add(homeworkVo);
        }
        return Result.ok(homeworkVos);
    }

    @Override
    public void updateHomework(HomeworkDto homeworkDto) {
        update(new LambdaUpdateWrapper<Homework>()
                .eq( homeworkDto.getId() != null,Homework::getId, homeworkDto.getId())
                .set(StringUtils.hasText(homeworkDto.getName()),Homework::getName, homeworkDto.getName())
                .set(StringUtils.hasText(homeworkDto.getDescription()),Homework::getDescription, homeworkDto.getDescription())
                .set(homeworkDto.getScore() != null,Homework::getScore, homeworkDto.getScore())
                .set(homeworkDto.getTime() != null,Homework::getTime, homeworkDto.getTime())
                .set(homeworkDto.getStatus() != null,Homework::getStatus, homeworkDto.getStatus()));
    }

    @Override
    public HomeworkDetailVo getHomeworkDetail(Long id) {
        Homework homework = getById(id);
        HomeworkDetailVo homeworkDetailVo = BeanUtil.copyProperties(homework, HomeworkDetailVo.class);
        if (homework.getPublisherId() != null){
            homeworkDetailVo.setPublisherName(userService.getById(homework.getPublisherId()).getUsername());
        }
        if (homework.getDocumentId() != null){
            homeworkDetailVo.setDocumentName(classManageService.getById(homework.getDocumentId()).getName());
        }
        if (homework.getSubjectId() != null){
            homeworkDetailVo.setSubjectName(subjectService.getById(homework.getSubjectId()).getSubjectName());
        }
        return homeworkDetailVo;
    }

    @Override
    public List<HomeworkVo> adminPageHomework(Integer current, Integer pageSize, Long subjectId) {
        Page<Homework> homeworkPage = new Page<>(current,pageSize);
        Page<Homework> page = page(homeworkPage, new LambdaQueryWrapper<Homework>()
                .eq(subjectId != null, Homework::getSubjectId, subjectId));
        List<Homework> records = page.getRecords();
        ArrayList<HomeworkVo> homeworkVos = new ArrayList<>();
        for (Homework record : records) {
            HomeworkVo homeworkVo = new HomeworkVo();
            homeworkVo.setId(record.getId());
            homeworkVo.setName(record.getName());
            if (record.getSubjectId() != null)homeworkVo.setSubjectName(subjectService.getById(record.getSubjectId()).getSubjectName());
            homeworkVo.setTime(record.getTime());
            homeworkVo.setScore(record.getScore());
            homeworkVo.setStatus(record.getStatus());
            homeworkVos.add(homeworkVo);
        }
        return homeworkVos;
    }

    @Override
    public Result<List<HomeworkVo>> studentMyHomework(Integer current, Integer pageSize, Long subjectId, String name) {
        Page<Homework> homeworkPage = new Page<>(current,pageSize);
        Page<Homework> page = page(homeworkPage, new LambdaQueryWrapper<Homework>()
                .eq(subjectId != null, Homework::getSubjectId, subjectId)
                .like(name != null, Homework::getName, name)
                .eq(Homework::getPublisherId, LoginUserHolder.getLoginUser().getUserId()));
        List<Homework> records = page.getRecords();
        ArrayList<HomeworkVo> homeworkVos = new ArrayList<>();
        for (Homework record : records) {
            HomeworkVo homeworkVo = new HomeworkVo();
            homeworkVo.setId(record.getId());
            homeworkVo.setName(record.getName());
            homeworkVo.setSubjectName(subjectService.getById(record.getSubjectId()).getSubjectName());
            homeworkVo.setTime(record.getTime());
            homeworkVo.setScore(record.getScore());
            List<Questions> questions = questionsMapper.selectList(new LambdaQueryWrapper<Questions>().eq(Questions::getHomeworkId, record.getId()));
            if (questions.isEmpty()){
                homeworkVo.setStatus(1);
            } else {
                List<Long> list = questions.stream().map(Questions::getId).toList();
                List<StudentQuestionRecords> studentQuestionRecords = studentQuestionRecordsMapper.selectList(new LambdaQueryWrapper<StudentQuestionRecords>()
                        .in(StudentQuestionRecords::getQuestionId, list));
                if (studentQuestionRecords.isEmpty()){
                    homeworkVo.setStatus(1);
                } else {
                    homeworkVo.setStatus(0);
                }
            }
            homeworkVos.add(homeworkVo);
        }
        return Result.ok(homeworkVos);
    }

    @Override
    public void publishHomework(Long homeworkId) {
        List<Questions> questions = questionsMapper.selectList(new LambdaQueryWrapper<Questions>()
                .eq(Questions::getHomeworkId, homeworkId));
        if (questions.isEmpty()){
            throw new TeachException(ResultCodeEnum.QUESTION_NOT_EXIST);
        }
        update(new LambdaUpdateWrapper<Homework>()
                .eq(Homework::getId, homeworkId)
                .set(Homework::getStatus, 1));
    }
}
