package com.itzhong.server.Tools;

import com.itzhong.model.entity.HomeworkEvaluations;
import com.itzhong.model.entity.Questions;
import com.itzhong.model.entity.StudentQuestionRecords;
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
public class EvaluateTools {

    private final IQuestionsService questionsService;

    private final IStudentQuestionRecordsService studentQuestionRecordsService;

    private final IHomeworkEvaluationsService homeworkEvaluationsService;

    @Tool(description = "获取该作业下的所有题目")
    public <T extends Questions> List<T> getAllQuestions(@ToolParam(required = false,description = "作业id")
                                                             Long homeworkId
            ,@ToolParam(required = false,description = "用户id") Long userId) {
        return questionsService.getQuestions(homeworkId,userId);
    }

    @Tool(description = "获取该作业下的所有学生的历史做题记录")
    public List<StudentQuestionRecords> getMyStudentRecords(@ToolParam(required = false,description = "作业id")
                                                             Long homeworkId,
                                                            @ToolParam(required = false,description = "用户id")
                                                            Long userId) {
        return studentQuestionRecordsService.getMyStudentRecords(homeworkId,userId);
    }

    @Tool(description = "保存评语")
    public void saveEvaluations(@ToolParam(required = false,description = "作业id")
                                                             Long homeworkId,
                                @ToolParam(required = false,description = "评语")
                                                             String evaluations,
                                @ToolParam(required = false,description = "用户id")
                                            Long userId) {
        HomeworkEvaluations homeworkEvaluations = new HomeworkEvaluations();
        homeworkEvaluations.setHomeworkId(homeworkId);
        homeworkEvaluations.setComment(evaluations);
        homeworkEvaluations.setUserId(userId);
        homeworkEvaluationsService.save(homeworkEvaluations);
    }
}
