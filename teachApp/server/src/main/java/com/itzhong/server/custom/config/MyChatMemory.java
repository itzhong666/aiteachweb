package com.itzhong.server.custom.config;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.itzhong.common.exception.TeachException;
import com.itzhong.common.result.ResultCodeEnum;
import com.itzhong.server.AIEntity.SerializableMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

import static com.itzhong.common.constant.RedisConstant.CHAT_PREFIX;

@Component
@Slf4j
@RequiredArgsConstructor
public class MyChatMemory implements ChatMemory {

    private final StringRedisTemplate template;

    // 统一使用的 ObjectMapper 实例
    private static final ObjectMapper REDIS_MAPPER = new ObjectMapper();

    static {
        REDIS_MAPPER.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        REDIS_MAPPER.configure(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES, false);
        //REDIS_MAPPER.configure(DeserializationFeature.ACCEPT_CASE_INSENSITIVE_PROPERTIES, true);
    }

    @Override
    public void add(String conversationId, List<Message> messages) {
        String key = CHAT_PREFIX + conversationId;

        for (Message message : messages) {
            try {
                String json = REDIS_MAPPER.writeValueAsString(message);
                template.opsForList().rightPush(key, json);
            } catch (JsonProcessingException e) {
                log.error("序列化消息失败：{}", message, e);
                throw new TeachException(ResultCodeEnum.SERVICE_ERROR);
            }
        }

        template.opsForList().trim(key, -15, -1); // 保留最近15条
    }

    @Override
    public List<Message> get(String conversationId) {
        String key = CHAT_PREFIX + conversationId;
        List<String> jsonList = template.opsForList().range(key, 0, -1);

        List<Message> messageList = new ArrayList<>();

        if (jsonList == null || jsonList.isEmpty()) {
            return messageList; // 返回空列表而不是 null
        }

        for (String json : jsonList) {
            try {
                SerializableMessage msg = REDIS_MAPPER.readValue(json, SerializableMessage.class);

                switch (msg.getMessageType()) {
                    case "USER" -> messageList.add(new UserMessage(msg.getText()));
                    case "ASSISTANT" -> messageList.add(new AssistantMessage(msg.getText()));
                    case "SYSTEM" -> messageList.add(new SystemMessage(msg.getText()));
                    default -> log.warn("未知的消息类型：{}", msg.getMessageType());
                }

            } catch (JsonProcessingException e) {
                log.error("【Redis反序列化失败】JSON内容：{}", json, e);
                throw new TeachException(ResultCodeEnum.SERVICE_ERROR);
            }
        }

        return messageList;
    }

    @Override
    public void clear(String conversationId) {
        String key = CHAT_PREFIX + conversationId;
        template.delete(key);
    }
}