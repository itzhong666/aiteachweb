package com.itzhong.server.student.service.impl;

import com.itzhong.server.student.service.AnalyzeService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
@RequiredArgsConstructor
public class AnalyzeServiceImpl implements AnalyzeService {

    private final ChatClient analysisClient;

    @Override
    public Flux<String> analyze(Long questionId) {
        return analysisClient.prompt()
                .user("题目id为:" + questionId)
                .stream()
                .content();
    }
}
