package com.itzhong.server.student.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itzhong.common.exception.TeachException;
import com.itzhong.common.login.LoginUserHolder;
import com.itzhong.common.result.ResultCodeEnum;
import com.itzhong.model.dto.StudentQuestionRecordsDto;
import com.itzhong.model.entity.HomeworkEvaluations;
import com.itzhong.model.entity.Questions;
import com.itzhong.model.entity.StudentQuestionRecords;
import com.itzhong.server.common.service.IStudentTeacherService;
import com.itzhong.server.student.mapper.StudentQuestionRecordsMapper;
import com.itzhong.server.student.service.IHomeworkEvaluationsService;
import com.itzhong.server.student.service.IQuestionsService;
import com.itzhong.server.student.service.IStudentQuestionRecordsService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itzhong.server.teacher.service.IHomeworkService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

import static com.itzhong.common.constant.RedisConstant.SAVE_RECORD_PREFIX;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author itzhong
 * @since 2025-06-19
 */
@Service
@RequiredArgsConstructor
public class StudentQuestionRecordsServiceImpl extends ServiceImpl<StudentQuestionRecordsMapper, StudentQuestionRecords> implements IStudentQuestionRecordsService {

    private final IQuestionsService questionsService;

    private final IHomeworkService homeworkService;

    private final IHomeworkEvaluationsService homeworkEvaluationsService;

    private final IStudentTeacherService studentTeacherService;

    private final StringRedisTemplate stringRedisTemplate;

    @Override
    public void saveRecord(List<StudentQuestionRecordsDto> studentQuestionRecordsDtos) {
        if (CollectionUtil.isEmpty(studentQuestionRecordsDtos)) {
            throw new TeachException(ResultCodeEnum.SERVICE_ERROR);
        }
        Long questionId = studentQuestionRecordsDtos.get(0).getQuestionId();
        Long homeworkId = questionsService.getById(questionId).getHomeworkId();
        String key = SAVE_RECORD_PREFIX + homeworkId + ":" + LoginUserHolder.getLoginUser().getUserId();
        if (stringRedisTemplate.hasKey(key)){
            throw new TeachException(ResultCodeEnum.SAVE_RECORD_ERROR);
        }
        ArrayList<StudentQuestionRecords> studentQuestionRecords1 = new ArrayList<>();
        for (StudentQuestionRecordsDto studentQuestionRecordsDto : studentQuestionRecordsDtos) {
            StudentQuestionRecords studentQuestionRecords = new StudentQuestionRecords();
            studentQuestionRecords.setQuestionId(studentQuestionRecordsDto.getQuestionId());
            studentQuestionRecords.setSubmittedAnswer(studentQuestionRecordsDto.getSubmittedAnswer());
            studentQuestionRecords.setStudentId(LoginUserHolder.getLoginUser().getUserId());
            studentQuestionRecords1.add(studentQuestionRecords);
        }
        for (StudentQuestionRecords studentQuestionRecords : studentQuestionRecords1) {
            save(studentQuestionRecords);
        }
        stringRedisTemplate.opsForValue().set(key, "1");
    }

    @Override
    public List<StudentQuestionRecords> getRecord(Long homeWorkId,Long userId) {
        List<Questions> list = questionsService.list(new LambdaQueryWrapper<Questions>()
                .eq(homeWorkId != null, Questions::getHomeworkId, homeWorkId));
        List<Long> ids = list.stream().map(Questions::getId).toList();
        List<StudentQuestionRecords> list1 = list(new LambdaQueryWrapper<StudentQuestionRecords>()
                .in(CollectionUtil.isNotEmpty(ids), StudentQuestionRecords::getQuestionId, ids)
                .eq(StudentQuestionRecords::getStudentId,userId));
        return list1;
    }

    @Override
    public List<StudentQuestionRecords> getAllRecord(Long homeworkId,Long userId) {
        List<HomeworkEvaluations> list = homeworkEvaluationsService.list(new LambdaQueryWrapper<HomeworkEvaluations>()
                .eq(HomeworkEvaluations::getUserId, userId));
        ArrayList<Long> ids = new ArrayList<>();
        for (HomeworkEvaluations homeworkEvaluations : list) {
            Integer subjectId1 = homeworkService.getById(homeworkId).getSubjectId();
            Integer subjectId2 = homeworkService.getById(homeworkEvaluations.getHomeworkId()).getSubjectId();
            if(subjectId1.equals(subjectId2)){
                ids.add(homeworkEvaluations.getHomeworkId());
            }
        }
        List<Long> ids1 =questionsService.getAllQuestionIds(ids);
        return list(new LambdaQueryWrapper<StudentQuestionRecords>()
                .in(CollectionUtil.isNotEmpty(ids1), StudentQuestionRecords::getQuestionId, ids1));
    }

    @Override
    public List<StudentQuestionRecords> getMyStudentRecords(Long homeworkId,Long userId) {
        List<Long> myStudentIds = studentTeacherService.MyStudentIds(userId);
        List<Long> questionIds = questionsService.list(new LambdaQueryWrapper<Questions>()
                .eq(Questions::getHomeworkId, homeworkId))
                .stream().map(Questions::getId).toList();
        return list(new LambdaQueryWrapper<StudentQuestionRecords>()
                .in(CollectionUtil.isNotEmpty(questionIds), StudentQuestionRecords::getQuestionId, questionIds)
                .in(CollectionUtil.isNotEmpty(myStudentIds), StudentQuestionRecords::getStudentId, myStudentIds));
    }


}
