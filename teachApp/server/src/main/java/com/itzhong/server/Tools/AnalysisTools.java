package com.itzhong.server.Tools;

import com.itzhong.model.entity.Questions;
import com.itzhong.server.student.service.IQuestionsService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AnalysisTools {

    private final IQuestionsService questionsService;

    @Tool(description = "获取问题信息")
    public <T extends Questions> T getQuestion(@ToolParam(required = false,description = "问题id")
                                                   Long questionId) {
        return questionsService.getOneQuestion(questionId);
    }
}
