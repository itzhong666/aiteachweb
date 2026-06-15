package com.itzhong.server.student.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itzhong.common.exception.TeachException;
import com.itzhong.common.login.LoginUserHolder;
import com.itzhong.common.result.ResultCodeEnum;
import com.itzhong.model.entity.*;
import com.itzhong.model.vo.*;
import com.itzhong.server.common.service.ISubjectService;
import com.itzhong.server.student.mapper.ErrorBookMapper;
import com.itzhong.server.student.mapper.QuestionsMapper;
import com.itzhong.server.student.service.*;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itzhong.server.teacher.service.IHomeworkService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static com.itzhong.common.constant.RedisConstant.GENERATE_EVALUATE_PREFIX;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author itzhong
 * @since 2025-06-18
 */
@Service
@RequiredArgsConstructor
public class QuestionsServiceImpl extends ServiceImpl<QuestionsMapper, Questions> implements IQuestionsService {

    private final IFillInBlankQuestionsService fillInBlankQuestionsService;

    private final IMultipleChoiceQuestionsService multipleChoiceQuestionsService;

    private final IShortAnswerQuestionsService shortAnswerQuestionsService;

    private final ITrueFalseQuestionsService trueFalseQuestionsService;

    private final IHomeworkEvaluationsService homeworkEvaluationsService;

    private final IHomeworkService homeworkService;

    private final StringRedisTemplate redisTemplate;

    private final ErrorBookMapper errorBookMapper;

    private final ISubjectService subjectService;

    @Override
    public <T extends Questions> List<T> getQuestions(Long id,Long userId) {
        if (id == null){
            throw new TeachException(ResultCodeEnum.SERVICE_ERROR);
        }
        List<Questions> list = list(new LambdaQueryWrapper<Questions>()
                .eq(Questions::getHomeworkId, id));
        String key = GENERATE_EVALUATE_PREFIX + id + ":" + userId;
        if (CollectionUtil.isEmpty(list)){
            if (Boolean.TRUE.equals(redisTemplate.hasKey(key))) {
                throw new TeachException(ResultCodeEnum.GENERATE_QUESTIONS_STATUS1);
            }
            throw new TeachException(ResultCodeEnum.GENERATE_QUESTIONS_STATUS2);
            }
        ArrayList<T> questions1 = new ArrayList<>();
        for (Questions questions : list) {
            Questions question = getQuestion(questions.getId());
            questions1.add((T) question);
        }
        return questions1;
    }

    @Override
    public List<Long> listIds(Long homeWorkId) {
        List<Questions> list = list(new LambdaQueryWrapper<Questions>()
                .eq(homeWorkId != null, Questions::getHomeworkId, homeWorkId));
        return list.stream().map(Questions::getInnerId).toList();
    }

    @Override
    public List<Long> getAllQuestionIds(List<Long> ids) {
        return list(new LambdaQueryWrapper<Questions>()
                .in(CollectionUtil.isNotEmpty(ids), Questions::getHomeworkId, ids))
                .stream().map(Questions::getId).toList();
    }

    @Override
    public <T extends Questions> List<T> getAllQuestions(Long homeWorkId,Long userId) {
        List<HomeworkEvaluations> list = homeworkEvaluationsService.list(new LambdaQueryWrapper<HomeworkEvaluations>()
                .eq(HomeworkEvaluations::getUserId, userId));
        ArrayList<Long> ids = new ArrayList<>();
        for (HomeworkEvaluations homeworkEvaluations : list) {
            Integer subjectId1 = homeworkService.getById(homeWorkId).getSubjectId();
            Integer subjectId2 = homeworkService.getById(homeworkEvaluations.getHomeworkId()).getSubjectId();
            if(subjectId1.equals(subjectId2)){
                ids.add(homeworkEvaluations.getHomeworkId());
            }
        }
        List<Long> allQuestionIds = getAllQuestionIds(ids);
        ArrayList<T> ts = new ArrayList<>();
        for (Long allQuestionId : allQuestionIds) {
            ts.add(getQuestion(allQuestionId));
        }
        return ts;
    }

    @Override
    public <T extends Questions> T getOneQuestion(Long questionId) {
         return getQuestion(questionId);
    }

    @Override
    public List<ErrorBookVo> getErrorBook(List<Long> questionIds, Long subjectId,  String homeworkName) {
        List<Questions> list = list(new LambdaQueryWrapper<Questions>()
                .in(CollectionUtil.isNotEmpty(questionIds), Questions::getId, questionIds));
        ArrayList<ErrorBookVo> errorBookVos = new ArrayList<>();
        for (Questions questions : list) {
            ErrorBookVo errorBookVo = new ErrorBookVo();
            errorBookVo.setQuestionId(questions.getId());
            errorBookVo.setQuestionType(questions.getQuestionType());
            Date createdAt = errorBookMapper.selectOne(new LambdaQueryWrapper<ErrorBook>()
                    .eq(ErrorBook::getQuestionId, questions.getId())
                    .eq(ErrorBook::getUserId, LoginUserHolder.getLoginUser().getUserId())).getCreatedAt();
            errorBookVo.setCreatedAt(createdAt);
            errorBookVo.setInnerId(questions.getInnerId());
            Homework homework = homeworkService.getById(questions.getHomeworkId());
            errorBookVo.setHomeworkName(homework.getName());
            errorBookVo.setSubjectName(subjectService.getById(homework.getSubjectId()).getSubjectName());
            errorBookVos.add(errorBookVo);
        }
        return errorBookVos;
    }

    @Override
    public String exportQuestions() {
       return "https://java-ai13.oss-cn-beijing.aliyuncs.com/9b1f9496-c934-4ace-9b53-a7be2c7b3282.xlsx";
    }

    private <T extends Questions> T getQuestion(Long id){
        Questions questions = getById(id);
        /**
         * 题目类型: 1=选择题, 2=判断题, 3=简答题, 4=填空题
         */
        if (questions.getQuestionType() == 1){
            MultipleChoiceQuestionsVo multipleChoiceQuestionsVo = BeanUtil.copyProperties(questions, MultipleChoiceQuestionsVo.class);
            MultipleChoiceQuestions multipleChoiceQuestions = multipleChoiceQuestionsService.getOne(new LambdaQueryWrapper<MultipleChoiceQuestions>()
                    .eq(MultipleChoiceQuestions::getQuestionId, questions.getId()));
            BeanUtil.copyProperties(multipleChoiceQuestions, multipleChoiceQuestionsVo);
            return (T) multipleChoiceQuestionsVo;
        }else if (questions.getQuestionType() == 2){
            TrueFalseQuestionsVo trueFalseQuestionsVo = BeanUtil.copyProperties(questions, TrueFalseQuestionsVo.class);
            TrueFalseQuestions trueFalseQuestions = trueFalseQuestionsService.getOne(new LambdaQueryWrapper<TrueFalseQuestions>()
                    .eq(TrueFalseQuestions::getQuestionId, questions.getId()));
            BeanUtil.copyProperties(trueFalseQuestions, trueFalseQuestionsVo);
            return (T) trueFalseQuestionsVo;
        }else if (questions.getQuestionType() == 3){
            ShortAnswerQuestionsVo shortAnswerQuestionsVo = BeanUtil.copyProperties(questions, ShortAnswerQuestionsVo.class);
            ShortAnswerQuestions shortAnswerQuestions = shortAnswerQuestionsService.getOne(new LambdaQueryWrapper<ShortAnswerQuestions>()
                    .eq(ShortAnswerQuestions::getQuestionId, questions.getId()));
            BeanUtil.copyProperties(shortAnswerQuestions, shortAnswerQuestionsVo);
            return (T) shortAnswerQuestionsVo;
        } else if (questions.getQuestionType() == 4){
            FillInBlankQuestionsVo fillInBlankQuestionsVo = BeanUtil.copyProperties(questions, FillInBlankQuestionsVo.class);
            FillInBlankQuestions fillInBlankQuestions = fillInBlankQuestionsService.getById(questions.getId());
            BeanUtil.copyProperties(fillInBlankQuestions, fillInBlankQuestionsVo);
            fillInBlankQuestionsVo.setAnswers(fillInBlankQuestions.getAnswers());
            return (T) fillInBlankQuestionsVo;
        } else {
            throw new TeachException(ResultCodeEnum.SERVICE_ERROR);
        }
    }
}
