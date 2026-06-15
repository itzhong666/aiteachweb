package com.itzhong.server.student.service.impl;

import com.itzhong.server.student.service.SelfTestService;
import com.itzhong.server.teacher.service.IHomeworkService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;


import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SelfTestServiceImpl implements SelfTestService {

    private final ChatClient selfTestClient;

    private final IHomeworkService homeworkService;

    @Override
    public void getSelfTest(String need, Long homeworkId, Long userId) {

        Double score = homeworkService.getById(homeworkId).getScore();
        System.out.println(selfTestClient.prompt()
                .user("该考核总分为："+score+"，请您合理分配分数"+"; "+"对应题库ID为：" + homeworkId +"; "+"用户需求为："+need + ";用户id为:" + userId)
                .call()
                .content());
    }
}
