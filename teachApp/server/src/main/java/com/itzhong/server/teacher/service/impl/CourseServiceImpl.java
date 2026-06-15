package com.itzhong.server.teacher.service.impl;


import com.itzhong.model.dto.ClassDto;
import com.itzhong.model.dto.CourseDto;
import com.itzhong.server.Tools.CourseTools;
import com.itzhong.server.teacher.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import static com.itzhong.common.constant.SystemConstants.CLASS_SYSTEM_PROMPT;
import static com.itzhong.common.constant.SystemConstants.SAVE_CLASS_SYSTEM_PROMPT;

@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    private final VectorStore vectorStore;

    private final ChatClient chatClient;

    private final CourseTools courseTools;

    @Override
    public void generateCourse(ClassDto classDto) {
        String docIdStr = String.valueOf(classDto.getDocumentId());

        SearchRequest request = SearchRequest.builder()
                .query("我需要课程的基本信息，以便生成课件")
                .topK(12)
                .similarityThreshold(0.6)
                .filterExpression("docId == '" + docIdStr + "'")
                .build();

        QuestionAnswerAdvisor build = QuestionAnswerAdvisor.builder(vectorStore).searchRequest(request).build();

        String content = chatClient.prompt()
                .system(CLASS_SYSTEM_PROMPT)
                .advisors(build)
                .user("用户的需求是：" + classDto.getNeed() + "，" + "请根据知识库生成课件，保持严谨和准确性。")
                .call()
                .content();

        CourseDto courseDto = new CourseDto();
        courseDto.setName(classDto.getName());
        courseDto.setDocument(content);
        courseDto.setSubject_id(classDto.getSubject_id());
        courseDto.setDocumentId(classDto.getDocumentId());
        courseDto.setUserId(classDto.getUserId());
        saveCourse(courseDto);
    }

    @Override
    public void saveCourse(CourseDto courseDto) {
        String prompt = SAVE_CLASS_SYSTEM_PROMPT.formatted(courseDto.getDocument());
        Long userId = courseDto.getUserId();
        chatClient.prompt()
                .tools(courseTools)
                .system(prompt)
                .user("课件基本信息为：" + courseDto.toString() + "userId = " + userId + "。请将课件信息存入数据库，并返回保存完毕。")
                .call()
                .content();
    }
}
