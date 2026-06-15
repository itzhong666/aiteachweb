package com.itzhong.server.teacher.controller;


import com.itzhong.common.exception.TeachException;
import com.itzhong.common.login.LoginUserHolder;
import com.itzhong.common.result.Result;
import com.itzhong.common.result.ResultCodeEnum;
import com.itzhong.model.dto.EvaluateDto;
import com.itzhong.model.dto.HomeworkDto;
import com.itzhong.model.vo.HomeworkEvaluationsVo;
import com.itzhong.model.vo.HomeworkVo;
import com.itzhong.server.student.service.IHomeworkEvaluationsService;
import com.itzhong.server.teacher.service.IHomeworkService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.itzhong.common.constant.RedisConstant.GENERATE_EVALUATE_PREFIX;

/**
 * <p>
 * 作业信息表 前端控制器
 * </p>
 *
 * @author itzhong
 * @since 2025-06-18
 */
@RestController
@RequestMapping("/teacher/homework")
@Tag(name = "老师考核信息表")
@RequiredArgsConstructor
public class TeacherHomeworkController {

    private final IHomeworkService homeworkService;

    private final RabbitTemplate rabbitTemplate;

    private final IHomeworkEvaluationsService homeworkEvaluationsService;

    private final StringRedisTemplate redisTemplate;

    @PostMapping
    @Operation(summary = "添加作业")
    public Result addHomework(@RequestBody HomeworkDto homeworkDto){
        homeworkService.addHomework(homeworkDto);
        return Result.ok();
    }
    @DeleteMapping("{id}")
    @Operation(summary = "删除作业")
    public Result deleteHomework(@PathVariable Long id){
        homeworkService.removeById(id);
        return Result.ok();
    }

    @PutMapping
    @Operation(summary = "更改作业信息,也可更改作业状态")
    public Result updateHomework(@RequestBody HomeworkDto homeworkDto){
        homeworkService.updateHomework(homeworkDto);
        return Result.ok();
    }
    @PutMapping("{homeworkId}")
    @Operation(summary = "发布考核")
    public Result publishHomework(@PathVariable Long homeworkId){
        homeworkService.publishHomework(homeworkId);
        return Result.ok();
    }

    @GetMapping("page")
    @Operation(summary = "老师分页查看考核信息")
    public Result<List<HomeworkVo>> pageHomework(@RequestParam(defaultValue = "0") Integer current,
                                                 @RequestParam(defaultValue = "10") Integer pageSize,
                                                 Long subjectId, String name) {
        return homeworkService.pageHomework(current, pageSize, subjectId, name);
    }

    @PostMapping("evaluate")
    @Operation(summary = "老师生成学生做题评语")
    public Result evaluate(Long homeworkId) {
        String key = GENERATE_EVALUATE_PREFIX + homeworkId + ":" + LoginUserHolder.getLoginUser().getUserId();
        if (Boolean.TRUE.equals(redisTemplate.hasKey(key))) {
            throw new TeachException(ResultCodeEnum.GENERATE_EVALUATE_ERROR);
        }
        EvaluateDto evaluateDto = new EvaluateDto();
        evaluateDto.setHomeworkId(homeworkId);
        evaluateDto.setUserId(LoginUserHolder.getLoginUser().getUserId());
        try {
            rabbitTemplate.convertAndSend("evaluate.direct","evaluate.success",evaluateDto);
        } catch (AmqpException e) {
            throw new RuntimeException(e);
        }
        redisTemplate.opsForValue().set(key, "1");
        return Result.ok();
    }

    @GetMapping("getStudentRecord/{id}")
    @Operation(summary = "老师查看学生作业情况")
    public Result<List<HomeworkEvaluationsVo>> getStudentRecord(@PathVariable Long id){
        return Result.ok(homeworkEvaluationsService.getStudentRecord(id));
    }

    @GetMapping("/getEvaluation/{id}")
    @Operation(summary = "老师查看总评语")
    public Result<String> getEvaluation(@PathVariable Long id){
        return Result.ok(homeworkEvaluationsService.getEvaluation(id));
    }

}
