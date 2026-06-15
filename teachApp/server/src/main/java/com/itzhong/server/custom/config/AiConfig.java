package com.itzhong.server.custom.config;


import com.itzhong.common.constant.SystemConstants;
import com.itzhong.server.Tools.AnalysisTools;
import com.itzhong.server.Tools.CorrectTools;
import com.itzhong.server.Tools.EvaluateTools;
import com.itzhong.server.Tools.QuestionTools;
import org.springframework.ai.chat.client.ChatClient;

import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;

import org.springframework.ai.chat.model.ChatModel;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class AiConfig {

    private final QuestionTools questionTools;

    private final CorrectTools correctTools;

    private final EvaluateTools evaluateTools;

    private final AnalysisTools analysisTools;

    @Bean
    public ChatClient chatClient(ChatModel chatModel) {
        return ChatClient.builder(chatModel)
                .defaultAdvisors(
                new SimpleLoggerAdvisor()
                )
                .build();
    }

    @Bean
    public ChatClient learnChatClient(ChatModel model, MyChatMemory chatMemory) {

        return ChatClient.builder(model)
                .defaultSystem(SystemConstants.LEARN_SYSTEM_PROMPT)
                .defaultAdvisors(
                        new SimpleLoggerAdvisor(),
                        MessageChatMemoryAdvisor.builder(chatMemory).build()
                )
                .build();
    }
    @Bean
    public ChatClient testClient(ChatModel model) {
        return ChatClient.builder(model)
                .defaultTools(questionTools)
                .defaultSystem(SystemConstants.GENERATE_QUESTION_SYSTEM_PROMPT)
                .defaultAdvisors(
                        new SimpleLoggerAdvisor()
                )
                .build();
    }

    @Bean
    public ChatClient correctClient(ChatModel model) {
        return ChatClient.builder(model)
                .defaultTools(correctTools)
                .defaultSystem(SystemConstants.GENERATE_COMMENT_SYSTEM_PROMPT)
                .defaultAdvisors(
                        new SimpleLoggerAdvisor()
                )
                .build();
    }

    @Bean
    public ChatClient selfTestClient(ChatModel model) {
        return ChatClient.builder(model)
                .defaultTools(questionTools)
                .defaultSystem(SystemConstants.GENERATE_SELF_TEST_SYSTEM_PROMPT)
                .defaultAdvisors(
                        new SimpleLoggerAdvisor()
                )
                .build();
    }

    @Bean
    public ChatClient evaluateClient(ChatModel model){
        return ChatClient.builder(model)
                .defaultTools(evaluateTools)
                .defaultSystem(SystemConstants.EVALUATE_SYSTEM_PROMPT)
                .defaultAdvisors(
                        new SimpleLoggerAdvisor()
                )
                .build();
    }

    @Bean
    public ChatClient analysisClient(ChatModel model){
        return ChatClient.builder(model)
                .defaultTools(analysisTools)
                .defaultSystem(SystemConstants.ANALYSIS_SYSTEM_PROMPT)
                .defaultAdvisors(
                        new SimpleLoggerAdvisor()
                )
                .build();
    }
}





