package com.itzhong.server.teacher.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.itzhong.model.dto.CourseQuery;
import com.itzhong.model.entity.CourseLessonPlan;
import com.itzhong.model.vo.CourseLessonPlanVo;
import com.itzhong.model.vo.CourseManageVo;
import com.itzhong.model.vo.CourseVo;

import java.util.List;

public interface CourseLessonService  extends IService<CourseLessonPlan> {
    List<CourseVo> pageCourse(CourseQuery courseQuery);

    CourseLessonPlanVo detailCourse(Long id);

    List<CourseManageVo> adminPageCourse(CourseQuery courseQuery);

    String exportCourse(CourseQuery courseQuery);
}
