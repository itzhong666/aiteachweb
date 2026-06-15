package com.itzhong.server.student.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itzhong.common.constant.SystemConstants;
import com.itzhong.common.login.LoginUserHolder;
import com.itzhong.model.entity.Chat;
import com.itzhong.model.vo.ChatVo;
import com.itzhong.server.AIEntity.MessageVo;
import com.itzhong.server.admin.service.ClassManageService;
import com.itzhong.server.custom.config.MyChatMemory;
import com.itzhong.server.student.service.AiLearnService;
import com.itzhong.server.student.service.IChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;

import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;


import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;


import java.util.ArrayList;
import java.util.List;

import static com.itzhong.common.constant.RedisConstant.CHAT_MEMORY_CONVERSATION_ID_KEY;


@Service
@RequiredArgsConstructor
public class AiLearnServiceImpl implements AiLearnService {

    private final VectorStore vectorStore;

    private final ChatClient learnChatClient;

    private final IChatService chatService;

    private final ClassManageService classManageService;

    private final MyChatMemory myChatMemory;


    @Override
    public Flux<String> chat(String question, Long chatId) {
        Long docId = chatService.getById(chatId).getDocumentId();
        String docIdStr = String.valueOf(docId);

        SearchRequest request = SearchRequest.builder()
                .similarityThreshold(0.6)
                .topK(2)
                .filterExpression("docId == '" + docIdStr + "'")
                .build();

        QuestionAnswerAdvisor build = QuestionAnswerAdvisor.builder(vectorStore).searchRequest(request).build();


        return learnChatClient.prompt()
                .advisors(a -> a.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId))
                .advisors(build)
                .user(question)
                .stream()
                .content();
    }

    @Override
    public Long newChatId(Long docId) {
        Long userId = LoginUserHolder.getLoginUser().getUserId();
        Chat chat = new Chat();
        chat.setUserId(userId);
        chat.setDocumentId(docId);
        chatService.save(chat);
        return chat.getId();
    }

    @Override
    public void deleteChat(Long chatId) {
        chatService.removeById(chatId);
    }

    @Override
    public List<ChatVo> getIds() {
        Long userId = LoginUserHolder.getLoginUser().getUserId();
        List<Chat> list = chatService.list(new LambdaQueryWrapper<Chat>().eq(Chat::getUserId, userId));
        ArrayList<ChatVo> chatVos = new ArrayList<>();
        for (Chat chat : list) {
            ChatVo chatVo = new ChatVo();
            chatVo.setId(chat.getId());
            chatVo.setName(classManageService.getById(chat.getDocumentId()).getName());
            chatVos.add(chatVo);
        }
        return chatVos;
    }

    @Override
    public List<MessageVo> getHistory(Long id) {
        List<Message> messages = myChatMemory.get(id.toString());
        return messages.stream().map(MessageVo::new).toList();
    }
}
