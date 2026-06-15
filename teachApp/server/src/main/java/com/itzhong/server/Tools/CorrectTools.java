package com.itzhong.server.Tools;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.itzhong.common.exception.TeachException;
import com.itzhong.common.result.ResultCodeEnum;
import com.itzhong.model.entity.HomeworkEvaluations;
import com.itzhong.model.entity.Questions;
import com.itzhong.model.entity.StudentQuestionRecords;
import com.itzhong.server.AIEntity.HomeworkEvaluationsAI;
import com.itzhong.server.AIEntity.ScoreAI;
import com.itzhong.server.student.service.IHomeworkEvaluationsService;
import com.itzhong.server.student.service.IQuestionsService;
import com.itzhong.server.student.service.IStudentQuestionRecordsService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class CorrectTools {

    private final IQuestionsService questionsService;

    private final IStudentQuestionRecordsService studentQuestionRecordsService;

    private final IHomeworkEvaluationsService homeworkEvaluationsService;

    @Tool(description = "获取该作业下的所有题目")
    public <T extends Questions> List<T> getQuestions(@ToolParam(required = false,
            description = "要批改作业的id") Long homeworkId,
                                                      @ToolParam(required = false,description = "用户id")
                                                      Long userId){
        if (homeworkId == null) {
            throw new TeachException(ResultCodeEnum.SERVICE_ERROR);
        }
        return questionsService.getQuestions(homeworkId,userId);
    }

    @Tool(description = "获取该学生此作业下的所有做题记录")
    public List<StudentQuestionRecords> getRecord(@ToolParam(required = false,
            description = "要批改作业的id")Long homeworkId,@ToolParam(required = false,description = "用户id")
    Long userId){
        if (homeworkId == null) {
            throw new TeachException(ResultCodeEnum.SERVICE_ERROR);
        }
        return studentQuestionRecordsService.getRecord(homeworkId,userId);
    }

    @Tool(description = "保存本次作业批改后的信息，如评语和总分")
    public void saveTotalRecord(@ToolParam(required = false,
            description = "本次作业批改后的信息")HomeworkEvaluationsAI homeworkEvaluationsAI){
        HomeworkEvaluations homeworkEvaluations = BeanUtil.copyProperties(homeworkEvaluationsAI, HomeworkEvaluations.class);
        homeworkEvaluationsService.save(homeworkEvaluations);
    }

    @Tool(description = "保存学生在该题目得到的分数")
    public void saveRecord(@ToolParam(required = false,
            description = "问题的id和得到的分数") ScoreAI scoreAI,
                           @ToolParam(required = false,
                                   description = "用户id") Long userId){
        studentQuestionRecordsService.update(new LambdaUpdateWrapper<StudentQuestionRecords>()
                .eq(StudentQuestionRecords::getStudentId,userId)
                .eq(scoreAI.getQuestionId() != null,StudentQuestionRecords::getQuestionId, scoreAI.getQuestionId())
                .set(scoreAI.getScore() != null,StudentQuestionRecords::getScore, scoreAI.getScore()));
    }
}
