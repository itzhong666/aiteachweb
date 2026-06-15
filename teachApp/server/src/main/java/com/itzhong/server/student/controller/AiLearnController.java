package com.itzhong.server.student.controller;

import com.itzhong.common.result.Result;
import com.itzhong.model.vo.ChatVo;
import com.itzhong.server.AIEntity.MessageVo;
import com.itzhong.server.student.service.AiLearnService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;

@RestController
@RequestMapping("/student/aiLearn")
@RequiredArgsConstructor
@Tag(name = "智能学习助手相关接口")
public class AiLearnController {

    private final AiLearnService aiLearnService;

    @PostMapping(value = "/chat", produces = "text/html;charset=UTF-8")
    @Operation(summary = "智能学习助手")
    public Flux<String> getAiLearn(String question, Long chatId){
        return aiLearnService.chat(question, chatId);
    }

    @PostMapping( "/new/{docId}")
    @Operation(summary = "新建会话")
    public Result<Long> newChatId(@PathVariable Long docId){
        return Result.ok(aiLearnService.newChatId(docId));
    }

    @DeleteMapping( "/delete/{chatId}")
    @Operation(summary = "删除会话")
    public Result deleteChatId(@PathVariable Long chatId){
        aiLearnService.deleteChat(chatId);
        return Result.ok();
    }

    @GetMapping( "/getIds")
    @Operation(summary = "获取所有Id")
    public Result<List<ChatVo>> getIds(){
        List<ChatVo> chatVos = aiLearnService.getIds();
        return Result.ok(chatVos);
    }

    @GetMapping( "/history/{id}")
    @Operation(summary = "获取聊天历史")
    public Result<List<MessageVo>> getIds(@PathVariable Long id){
        List<MessageVo> messageVos = aiLearnService.getHistory(id);
        return Result.ok(messageVos);
    }

}
