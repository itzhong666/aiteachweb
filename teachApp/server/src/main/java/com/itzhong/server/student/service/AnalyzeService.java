package com.itzhong.server.student.service;

import reactor.core.publisher.Flux;

public interface AnalyzeService {
    Flux<String> analyze(Long questionId);
}
