package com.itzhong.server.Tools;

import cn.hutool.core.bean.BeanUtil;

import com.itzhong.model.entity.CourseLessonPlan;
import com.itzhong.server.AIEntity.CourseLessonPlanAI;
import com.itzhong.server.teacher.service.CourseLessonService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CourseTools {

    private final CourseLessonService courseLessonService;

    @Tool(description = "保存课件")
    public void saveCourse(@ToolParam(required = false,
            description = "课件信息")CourseLessonPlanAI courseLessonPlanAI) {
        CourseLessonPlan courseLessonPlan = BeanUtil.copyProperties(courseLessonPlanAI, CourseLessonPlan.class);
        courseLessonService.save(courseLessonPlan);
    }
}
