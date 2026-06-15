package com.itzhong.server.student.controller;

import com.itzhong.common.constant.RedisConstant;
import com.itzhong.common.exception.TeachException;
import com.itzhong.common.login.LoginUserHolder;
import com.itzhong.common.result.Result;
import com.itzhong.common.result.ResultCodeEnum;
import com.itzhong.model.dto.CorrectDto;
import com.itzhong.model.entity.HomeworkEvaluations;
import com.itzhong.server.student.service.IHomeworkEvaluationsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/student/correct")
@Tag(name = "批改相关接口")
@RequiredArgsConstructor
public class CorrectController {

    private final RabbitTemplate rabbitTemplate;

    private final IHomeworkEvaluationsService homeworkEvaluationsService;

    private final StringRedisTemplate redisTemplate;

    @PostMapping("{homeworkId}")
    @Operation(summary = "批改作业")
    public Result correct(@PathVariable Long homeworkId) {
        String key = RedisConstant.GENERATE_CORRECT_PREFIX + homeworkId + ":" + LoginUserHolder.getLoginUser().getUserId();
        if (redisTemplate.hasKey(key)){
            throw new TeachException(ResultCodeEnum.SAVE_RECORD_ERROR);
        }
        CorrectDto correctDto = new CorrectDto();
        correctDto.setHomeworkId(homeworkId);
        correctDto.setUserId(LoginUserHolder.getLoginUser().getUserId());
        rabbitTemplate.convertAndSend("correct.direct","correct.success",correctDto);
        redisTemplate.opsForValue().set(key, "1");
        return Result.ok();
    }

    @GetMapping("{homeworkId}")
    @Operation(summary = "获取做题情况")
    public Result<HomeworkEvaluations> getHomeWorkEvaluation(@PathVariable Long homeworkId) {
        return Result.ok(homeworkEvaluationsService.getHomeWorkEvaluation(homeworkId));
    }
}
