package com.itzhong.server.student.controller;

import com.itzhong.common.exception.TeachException;
import com.itzhong.common.login.LoginUserHolder;
import com.itzhong.common.result.Result;
import com.itzhong.common.result.ResultCodeEnum;
import com.itzhong.model.dto.TestDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.itzhong.common.constant.RedisConstant.GENERATE_SELF_PREFIX;

@RestController
@RequestMapping("/student/selfTest")
@RequiredArgsConstructor
@Tag(name = "学生自我检测相关接口")
public class SelfTestController {

    private final StringRedisTemplate redisTemplate;

    private final RabbitTemplate rabbitTemplate;

    @PostMapping
    @Operation(summary = "生成学生自我检测题目")
    public Result getSelfTest(String need,Long homeworkId) {
        String key = GENERATE_SELF_PREFIX + homeworkId + ":" + LoginUserHolder.getLoginUser().getUserId();
        if (Boolean.TRUE.equals(redisTemplate.hasKey(key))) {
            throw new TeachException(ResultCodeEnum.GENERATE_TEST_ERROR);
        }
        try {
            rabbitTemplate.convertAndSend("selfTest.direct", "selfTest.success", new TestDto(homeworkId,need,LoginUserHolder.getLoginUser().getUserId()));
        } catch (AmqpException e) {
            throw new RuntimeException(e);
        }
        redisTemplate.opsForValue().set(key, "1");
        return Result.ok();
    }
}
