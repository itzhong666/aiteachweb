package com.itzhong.server.Tools;

import cn.hutool.core.bean.BeanUtil;
import com.itzhong.common.exception.TeachException;
import com.itzhong.common.result.ResultCodeEnum;
import com.itzhong.model.entity.*;
import com.itzhong.server.AIEntity.FillInBlankQuestionsAI;
import com.itzhong.server.AIEntity.MultipleChoiceQuestionsAI;
import com.itzhong.server.AIEntity.ShortAnswerQuestionsAI;
import com.itzhong.server.AIEntity.TrueFalseQuestionsAI;
import com.itzhong.server.student.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class QuestionTools {

    private final IQuestionsService questionsService;

    private final IFillInBlankQuestionsService fillInBlankQuestionsService;

    private final IMultipleChoiceQuestionsService multipleChoiceQuestionsService;

    private final IShortAnswerQuestionsService shortAnswerQuestionsService;

    private final ITrueFalseQuestionsService trueFalseQuestionsService;

    private final IStudentQuestionRecordsService studentQuestionRecordsService;


    @Tool(description = "保存选择题")
    public void saveMultipleChoiceQuestions(@ToolParam(required = false, description = "选择题信息")
                                                MultipleChoiceQuestionsAI multipleChoiceQuestionsAI){
        Questions questions = BeanUtil.copyProperties(multipleChoiceQuestionsAI, Questions.class);
        boolean save = questionsService.save(questions);
        if (!save) {
            throw new TeachException(ResultCodeEnum.SAVE_ERROR);
        }
        MultipleChoiceQuestions multipleChoiceQuestions = BeanUtil.copyProperties(multipleChoiceQuestionsAI, MultipleChoiceQuestions.class);
        multipleChoiceQuestions.setQuestionId(questions.getId());
        boolean save1 = multipleChoiceQuestionsService.save(multipleChoiceQuestions);
        if (!save1) {
            throw new TeachException(ResultCodeEnum.SAVE_ERROR);
        }
    }

    @Tool(description = "保存判断题")
    public void saveTrueFalseQuestions(@ToolParam(required = false, description = "判断题信息")
                                           TrueFalseQuestionsAI trueFalseQuestionsAI){
        Questions questions = BeanUtil.copyProperties(trueFalseQuestionsAI, Questions.class);
        boolean save = questionsService.save(questions);
        if (!save) {
            throw new TeachException(ResultCodeEnum.SAVE_ERROR);
        }
        TrueFalseQuestions trueFalseQuestions = BeanUtil.copyProperties(trueFalseQuestionsAI, TrueFalseQuestions.class);
        trueFalseQuestions.setQuestionId(questions.getId());
        boolean save1 = trueFalseQuestionsService.save(trueFalseQuestions);
        if (!save1) {
            throw new TeachException(ResultCodeEnum.SAVE_ERROR);
        }
    }

    @Tool(description = "保存填空题")
    public void saveFillInBlankQuestions(@ToolParam(required = false, description = "填空题信息")
                                             FillInBlankQuestionsAI fillInBlankQuestionsAI){
        Questions questions = BeanUtil.copyProperties(fillInBlankQuestionsAI, Questions.class);
        boolean save = questionsService.save(questions);
        if (!save) {
            throw new TeachException(ResultCodeEnum.SAVE_ERROR);
        }
        FillInBlankQuestions fillInBlankQuestions = BeanUtil.copyProperties(fillInBlankQuestionsAI, FillInBlankQuestions.class);
        fillInBlankQuestions.setQuestionId(questions.getId());
        boolean save1 = fillInBlankQuestionsService.save(fillInBlankQuestions);
        if (!save1) {
            throw new TeachException(ResultCodeEnum.SAVE_ERROR);
        }
    }

    @Tool(description = "保存简答题")
    public void saveShortAnswerQuestions(@ToolParam(required = false, description = "简答题信息")
                                             ShortAnswerQuestionsAI shortAnswerQuestionsAI){
        Questions questions = BeanUtil.copyProperties(shortAnswerQuestionsAI, Questions.class);
        boolean save = questionsService.save(questions);
        if (!save) {
            throw new TeachException(ResultCodeEnum.SAVE_ERROR);
        }
        ShortAnswerQuestions shortAnswerQuestions = BeanUtil.copyProperties(shortAnswerQuestionsAI, ShortAnswerQuestions.class);
        shortAnswerQuestions.setQuestionId(questions.getId());
        boolean save1 = shortAnswerQuestionsService.save(shortAnswerQuestions);
        if (!save1) {
            throw new TeachException(ResultCodeEnum.SAVE_ERROR);
        }
    }

    @Tool(description = "获取用户历史做题记录")
    public List<StudentQuestionRecords> getAllRecords(@ToolParam (required = false, description = "对应题库id") Long homeworkId,
                                                      @ToolParam(required = false, description = "用户id") Long userId) {
        return studentQuestionRecordsService.getAllRecord(homeworkId, userId);
    }

    @Tool(description = "获取用户历史题目信息")
    public <T extends Questions> List<T> getAllQuestions(@ToolParam (required = false, description = "对应题库id") Long homeWorkId,
                                                         @ToolParam(required = false, description = "用户id") Long userId) {
        return questionsService.getAllQuestions(homeWorkId, userId);
    }
}
