package com.itzhong.model.dto;

import lombok.Data;

@Data
public class TeacherDto extends UserInfoDto{

    /**
     * 学科(大学以下使用)
     */
    private Integer subjectId;

    /**
     * 教师职称（如讲师、副教授、教授等）
     */
    private Integer teacherTitleId;
}
