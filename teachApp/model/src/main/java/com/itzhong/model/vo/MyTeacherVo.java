package com.itzhong.model.vo;

import lombok.Data;

@Data
public class MyTeacherVo extends MyVo{

    private Long id;

    /**
     * 学科(大学以下使用)
     */
    private String subjectName;

    /**
     * 教师职称（如讲师、副教授、教授等）
     */
    private String teacherTitleName;
}
