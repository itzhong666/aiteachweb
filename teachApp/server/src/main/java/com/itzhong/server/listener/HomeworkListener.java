package com.itzhong.server.listener;

import com.itzhong.model.dto.ClassDto;
import com.itzhong.model.dto.CorrectDto;
import com.itzhong.model.dto.EvaluateDto;
import com.itzhong.model.dto.TestDto;
import com.itzhong.server.student.service.CorrectService;
import com.itzhong.server.student.service.SelfTestService;
import com.itzhong.server.teacher.service.CourseService;
import com.itzhong.server.teacher.service.TeacherEvaluationService;
import com.itzhong.server.teacher.service.TestService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class HomeworkListener {

    private final TestService testService;

    private final SelfTestService selfTestService;

    private final CorrectService correctService;

    private final TeacherEvaluationService teacherEvaluationService;

    private final CourseService courseService;

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "homework.success.queue", durable = "true"),
            exchange = @Exchange(name = "homework.direct"),
            key = "homework.success"
    ))
    public void HomeworkSuccess(TestDto testDto){
        testService.generateTest(testDto.getHomeworkId(),testDto.getUserNeed(),testDto.getUserId());
    }

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "selfTest.success.queue", durable = "true"),
            exchange = @Exchange(name = "selfTest.direct"),
            key = "selfTest.success"
    ))
    public void SelfTestSuccess(TestDto testDto){
        selfTestService.getSelfTest(testDto.getUserNeed(),testDto.getHomeworkId(),testDto.getUserId());
    }

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "correct.success.queue", durable = "true"),
            exchange = @Exchange(name = "correct.direct"),
            key = "correct.success"
    ))
    public void CorrectSuccess(CorrectDto correctDto){
        correctService.correct(correctDto);
    }

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "evaluate.success.queue", durable = "true"),
            exchange = @Exchange(name = "evaluate.direct"),
            key = "evaluate.success"
    ))
    public void EvaluateSuccess(EvaluateDto evaluateDto){
        teacherEvaluationService.generateEvaluations(evaluateDto);
    }

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "course.success.queue", durable = "true"),
            exchange = @Exchange(name = "course.direct"),
            key = "course.success"
    ))
    public void CourseSuccess(ClassDto classDto){
        courseService.generateCourse(classDto);
    }
}