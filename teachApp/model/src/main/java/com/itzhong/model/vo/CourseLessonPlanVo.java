package com.itzhong.model.vo;


import lombok.Data;

@Data
public class CourseLessonPlanVo extends CourseVo {

    private Long id;

    /**
     * 教学目标（JSON格式）
     */
    private String teachingGoals;

    /**
     * 教学内容结构（JSON格式）
     */
    private String contentStructure;

    /**
     * 时间分布建议（JSON格式）
     */
    private String timeDistribution;

    /**
     * 项目任务建议（JSON格式）
     */
    private String projectTasks;


}
