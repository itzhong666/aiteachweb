package com.itzhong.server.teacher.service;

import com.itzhong.model.dto.EvaluateDto;

public interface TeacherEvaluationService {
    void generateEvaluations(EvaluateDto evaluateDto);
}
