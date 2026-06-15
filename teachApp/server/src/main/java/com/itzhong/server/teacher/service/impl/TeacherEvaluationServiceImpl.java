package com.itzhong.server.teacher.service.impl;

import com.itzhong.model.dto.EvaluateDto;
import com.itzhong.server.teacher.service.TeacherEvaluationService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TeacherEvaluationServiceImpl implements TeacherEvaluationService {

    private final ChatClient evaluateClient;

    @Override
    public void generateEvaluations(EvaluateDto evaluateDto) {
        evaluateClient.prompt()
                .user("homeworkId:"+evaluateDto.getHomeworkId()+";userId:"+evaluateDto.getUserId())
                .call()
                .content();
    }
}
