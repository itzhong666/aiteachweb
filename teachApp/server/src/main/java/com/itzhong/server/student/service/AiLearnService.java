package com.itzhong.server.student.service;

import com.itzhong.model.vo.ChatVo;
import com.itzhong.server.AIEntity.MessageVo;
import reactor.core.publisher.Flux;

import java.util.List;

public interface AiLearnService {
    Flux<String> chat(String question, Long chatId);

    Long newChatId(Long id);

    void deleteChat(Long chatId);

    List<ChatVo> getIds();

    List<MessageVo> getHistory(Long id);
}
