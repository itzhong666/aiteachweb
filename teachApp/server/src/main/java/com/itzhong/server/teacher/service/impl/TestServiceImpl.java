package com.itzhong.server.teacher.service.impl;

import com.itzhong.model.entity.Homework;
import com.itzhong.server.teacher.service.IHomeworkService;
import com.itzhong.server.teacher.service.TestService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TestServiceImpl implements TestService {


    private final ChatClient testClient;

    private final VectorStore vectorStore;

    private final IHomeworkService homeworkService;

    @Override
    public void generateTest(Long homeworkId, String userNeed, Long userId) {
        Homework homework = homeworkService.getById(homeworkId);
        Long docId = homework.getDocumentId();
        String docIdStr = String.valueOf(docId);
        SearchRequest request = SearchRequest.builder()
                .query("请提取出知识库的重要信息，以便我生成题目")
                .similarityThreshold(0.6)
                .topK(15)
                .filterExpression("docId == '" + docIdStr + "'")
                .build();

        QuestionAnswerAdvisor build = QuestionAnswerAdvisor.builder(vectorStore).searchRequest(request).build();

        Double score = homework.getScore();
        testClient.prompt()
                .user("该考核总分为："+score+"，请您合理分配分数"+"对应作业ID为：" + homeworkId +"; "+"用户需求为："+userNeed + ";用户id为:" + userId)
                .advisors(build)
                .call()
                .content();

    }
}
