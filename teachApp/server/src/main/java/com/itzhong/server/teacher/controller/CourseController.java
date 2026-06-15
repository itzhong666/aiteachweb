package com.itzhong.server.teacher.controller;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.itzhong.common.exception.TeachException;
import com.itzhong.common.login.LoginUserHolder;
import com.itzhong.common.result.Result;
import com.itzhong.common.result.ResultCodeEnum;
import com.itzhong.model.dto.ClassDto;
import com.itzhong.model.dto.CourseLessonDto;
import com.itzhong.model.dto.CourseQuery;
import com.itzhong.model.entity.CourseLessonPlan;
import com.itzhong.model.vo.CourseLessonPlanVo;
import com.itzhong.model.vo.CourseVo;
import com.itzhong.server.teacher.service.CourseLessonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.apache.poi.util.StringUtil;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.itzhong.common.constant.RedisConstant.GENERATE_COURSE_PREFIX;

@RestController
@RequestMapping("/teacher/course")
@Tag(name = "教师课件相关接口")
@RequiredArgsConstructor
public class CourseController {


    private final CourseLessonService courseLessonService;

    private final StringRedisTemplate redisTemplate;

    private final RabbitTemplate rabbitTemplate;

    @PostMapping( "/generate")
    @Operation(summary = "生成课件")
    public Result generateCourse(@RequestBody ClassDto classDto) {
        String key = GENERATE_COURSE_PREFIX + classDto.getDocumentId() + ":" + LoginUserHolder.getLoginUser().getUserId();
        if (Boolean.TRUE.equals(redisTemplate.hasKey(key))) {
            throw new TeachException(ResultCodeEnum.GENERATE_COURSE_ERROR);
        }
        classDto.setUserId(LoginUserHolder.getLoginUser().getUserId());
        try {
            rabbitTemplate.convertAndSend("course.direct","course.success",classDto);
        } catch (AmqpException e) {
            throw new RuntimeException(e);
        }
        redisTemplate.opsForValue().set(key, "1");
        return Result.ok();
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除课件")
    public Result deleteCourse(@PathVariable Long id) {
        courseLessonService.removeById(id);
        return Result.ok();
    }

    @DeleteMapping("/deleteByIds")
    @Operation(summary = "批量删除课件")
    public Result deleteCourse(List<Long> ids) {
        courseLessonService.removeByIds(ids);
        return Result.ok();
    }

    @PutMapping("/update")
    @Operation(summary = "修改课件")
    public Result updateCourse(@RequestBody CourseLessonDto courseLessonDto) {
        CourseLessonPlan courseLessonPlan = BeanUtil.copyProperties(courseLessonDto, CourseLessonPlan.class);
        courseLessonService.update(new LambdaUpdateWrapper<CourseLessonPlan>()
                .eq(CourseLessonPlan::getId, courseLessonPlan.getId())
                .set(StringUtil.isNotBlank(courseLessonPlan.getTeachingGoals()) ,CourseLessonPlan::getTeachingGoals, courseLessonPlan.getTeachingGoals())
                .set(StringUtil.isNotBlank(courseLessonPlan.getContentStructure()) ,CourseLessonPlan::getContentStructure, courseLessonPlan.getContentStructure())
                .set(StringUtil.isNotBlank(courseLessonPlan.getTimeDistribution()) ,CourseLessonPlan::getTimeDistribution, courseLessonPlan.getTimeDistribution())
                .set(StringUtil.isNotBlank(courseLessonPlan.getProjectTasks()) ,CourseLessonPlan::getProjectTasks, courseLessonPlan.getProjectTasks()));
        return Result.ok();
    }

    @GetMapping("/detail/{id}")
    @Operation(summary = "查看课件详情")
    public Result<CourseLessonPlanVo> detailCourse(@PathVariable Long id) {
        CourseLessonPlanVo courseLessonPlan = courseLessonService.detailCourse(id);
        return Result.ok(courseLessonPlan);
    }

    @GetMapping("/page")
    @Operation(summary = "分页查看我的课件")
    public Result<List<CourseVo>> detailCourse(CourseQuery courseQuery) {
        List<CourseVo> courseLessonPlans =courseLessonService.pageCourse(courseQuery);
        return Result.ok(courseLessonPlans);
    }



}
