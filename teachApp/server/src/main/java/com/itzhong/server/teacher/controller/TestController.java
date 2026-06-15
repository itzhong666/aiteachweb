package com.itzhong.server.teacher.controller;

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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.itzhong.common.constant.RedisConstant.GENERATE_TEST_PREFIX;

@RequestMapping("/teacher/test")
@RestController
@Tag(name = "考核题目相关接口")
@RequiredArgsConstructor
public class TestController {


    private final RabbitTemplate rabbitTemplate;

    private final StringRedisTemplate redisTemplate;

    @PostMapping("/generateTest")
    @Operation(summary = "生成并保存考核题目")
    public Result generateTest(@RequestBody TestDto testDto){
        String key = GENERATE_TEST_PREFIX + testDto.getHomeworkId() + ":" + LoginUserHolder.getLoginUser().getUserId();
        if (Boolean.TRUE.equals(redisTemplate.hasKey(key))) {
            throw new TeachException(ResultCodeEnum.GENERATE_TEST_ERROR);
        }
        testDto.setUserId(LoginUserHolder.getLoginUser().getUserId());
        try {
            rabbitTemplate.convertAndSend("homework.direct","homework.success",testDto);
        } catch (AmqpException e) {
            throw new RuntimeException(e);
        }
        redisTemplate.opsForValue().set(key, "1");
        return Result.ok();
    }
}
