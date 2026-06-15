package com.itzhong.server.teacher.service;

import com.itzhong.model.dto.ClassDto;
import com.itzhong.model.dto.CourseDto;


public interface CourseService{
    void generateCourse(ClassDto classDto);

    void saveCourse(CourseDto courseDto);
}
