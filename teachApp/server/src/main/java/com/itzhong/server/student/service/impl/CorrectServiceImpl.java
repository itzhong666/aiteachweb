package com.itzhong.server.student.service.impl;

import com.itzhong.model.dto.CorrectDto;
import com.itzhong.server.student.service.CorrectService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CorrectServiceImpl implements CorrectService {

    private final ChatClient correctClient;

    @Override
    public String correct(CorrectDto correctDto) {
            return correctClient.prompt()
                .user("homeworkId:"+correctDto.getHomeworkId()+","+"userId:"+ correctDto.getUserId())
                .call()
                .content();
    }
}
